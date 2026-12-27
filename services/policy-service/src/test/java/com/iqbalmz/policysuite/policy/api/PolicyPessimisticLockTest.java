package com.iqbalmz.policysuite.policy.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.iqbalmz.policysuite.policy.repo.PolicyJpaEntity;
import com.iqbalmz.policysuite.policy.repo.PolicyJpaRepository;

@SpringBootTest
@Testcontainers
public class PolicyPessimisticLockTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired PolicyJpaRepository repository;
    @Autowired TransactionTemplate transactionTemplate;

    @Test
    void secondReader_waitsUntilFirstTransactionCommits() throws Exception {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        transactionTemplate.executeWithoutResult(status -> 
            repository.saveAndFlush(new PolicyJpaEntity(
                id,
                "Iqbal",
                "iqbal@example.com",
                new BigDecimal("120.00"),
                "USD",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                "DRAFT",
                now,
                now
            ))
        );

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch firstLocked = new CountDownLatch(1);
            CountDownLatch allowFirstToCommit = new CountDownLatch(1);

            Future<?> firstTx = pool.submit(() -> 
                transactionTemplate.executeWithoutResult(status -> {
                    PolicyJpaEntity policy = repository.findByIdForUpdate(id).orElseThrow();
                    policy.setHolderEmail("first@example.com");
                    policy.setUpdatedAt(Instant.now());
                    repository.saveAndFlush(policy);

                    firstLocked.countDown();
                    awaitQuietly(allowFirstToCommit);
                })
            );

            assertThat(firstLocked.await(10, TimeUnit.SECONDS)).isTrue();

            Future<Long> secondVersion = pool.submit(() -> 
                transactionTemplate.execute(status -> {
                    PolicyJpaEntity policy = repository.findByIdForUpdate(id).orElseThrow();
                    return policy.getVersion();
                })
            );

            Thread.sleep(300);
            assertThat(secondVersion.isDone())
                .as("second transaction should still be waiting for the row lock")
                .isFalse();

            allowFirstToCommit.countDown();
            firstTx.get(10, TimeUnit.SECONDS);

            Long versionSeenBySecond = secondVersion.get(10, TimeUnit.SECONDS);
            assertThat(versionSeenBySecond).isEqualTo(1L);
        } finally {
            pool.shutdownNow();
        }
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
