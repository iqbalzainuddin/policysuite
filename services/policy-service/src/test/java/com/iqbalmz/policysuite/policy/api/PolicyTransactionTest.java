package com.iqbalmz.policysuite.policy.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import javax.sql.DataSource;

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
import com.zaxxer.hikari.HikariDataSource;

@SpringBootTest
@Testcontainers
public class PolicyTransactionTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired PolicyJpaRepository repository;
    @Autowired TransactionTemplate transactionTemplate;
    @Autowired DataSource dataSource;

    @Test
    void runtimeExceptionAfterMutation_rollsBackChange() {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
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
        ));

        assertThatThrownBy(() -> 
            transactionTemplate.executeWithoutResult(status -> {
                PolicyJpaEntity policy = repository.findById(id).orElseThrow();
                policy.setHolderEmail("shouldnotpersist@example.com");
                policy.setUpdatedAt(Instant.now());
                repository.saveAndFlush(policy);

                // Simulate a later step in the same transaction failing
                throw new IllegalStateException("downstream failure");
            })
        ).isInstanceOf(IllegalStateException.class);

        PolicyJpaEntity after = repository.findById(id).orElseThrow();
        assertThat(after.getHolderEmail()).isEqualTo("iqbal@example.com");
    }

    @Test
    void hikariDevSettingsAreBound() throws SQLException {
        HikariDataSource hikari = dataSource.unwrap(HikariDataSource.class);
        
        assertThat(hikari.getMaximumPoolSize()).isEqualTo(10);
        assertThat(hikari.getConnectionTimeout()).isEqualTo(5000L);
        assertThat(hikari.getMaxLifetime()).isEqualTo(1800000L);
        assertThat(hikari.getLeakDetectionThreshold()).isEqualTo(20000L);
    }
}
