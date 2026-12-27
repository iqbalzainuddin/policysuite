package com.iqbalmz.policysuite.policy.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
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
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.iqbalmz.policysuite.policy.repo.PolicyJpaEntity;
import com.iqbalmz.policysuite.policy.repo.PolicyJpaRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class PolicyConcurrencyTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired PolicyJpaRepository repository;
    @Autowired TransactionTemplate transactionTemplate;

    @Test
    void concurrentUpdates_doNotLoseUpdate() throws Exception {
        JsonNode created = createPolicy("Iqbal", new BigDecimal("120.00"));
        String id = created.get("id").asString();
        long baseVersion = created.get("version").asLong();

        String updateA = updateJson(baseVersion, "First Writer", "130.00");
        String updateB = updateJson(baseVersion, "Second Writer", "140.00");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch start = new CountDownLatch(1);

            Future<MvcResult> futureA = pool.submit(() -> {
                start.await();
                return mockMvc.perform(put("/api/policies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateA))
                    .andReturn();
            });
            Future<MvcResult> futureB = pool.submit(() -> {
                start.await();
                return mockMvc.perform(put("/api/policies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateB))
                    .andReturn();
            });

            start.countDown();

            MvcResult resultA = futureA.get(15, TimeUnit.SECONDS);
            MvcResult resultB = futureB.get(15, TimeUnit.SECONDS);

            int statusA = resultA.getResponse().getStatus();
            int statusB = resultB.getResponse().getStatus();

            assertThat(List.of(statusA, statusB)).containsExactlyInAnyOrder(200, 409);

            MvcResult winner = statusA == 200 ? resultA : resultB;
            BigDecimal winnerPremium = objectMapper
                .readTree(winner.getResponse().getContentAsString())
                .get("premium").decimalValue();

            String finalBody = mockMvc.perform(get("/api/policies/{id}", id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
            JsonNode finalPolicy = objectMapper.readTree(finalBody);

            assertThat(finalPolicy.get("version").asLong()).isEqualTo(baseVersion + 1);
            assertThat(finalPolicy.get("premium").decimalValue()).isEqualByComparingTo(winnerPremium);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void staleDetachedEntity_isRejectedByVersionGuard() {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();

        transactionTemplate.executeWithoutResult(status -> repository.saveAndFlush(new PolicyJpaEntity(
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
        )));

        PolicyJpaEntity stale = transactionTemplate.execute(status -> 
            repository.findById(id).orElseThrow()
        );
        assertThat(stale.getVersion()).isZero();

        transactionTemplate.executeWithoutResult(status -> {
            PolicyJpaEntity fresh = repository.findById(id).orElseThrow();
            fresh.setHolderEmail("winner@example.com");
            fresh.setUpdatedAt(Instant.now());
            repository.saveAndFlush(fresh);
        });

        assertThatThrownBy(() -> 
            transactionTemplate.executeWithoutResult(status -> {
                stale.setHolderEmail("loser@example.com");
                stale.setUpdatedAt(Instant.now());
                repository.saveAndFlush(stale);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        PolicyJpaEntity finalPolicy = repository.findById(id).orElseThrow();

        assertThat(finalPolicy.getHolderEmail()).isEqualTo("winner@example.com");
        assertThat(finalPolicy.getVersion()).isEqualTo(1L);
    }

    private JsonNode createPolicy(String holderName, BigDecimal premium) throws Exception {
        String body = """
            {
                "holderName": "%s",
                "holderEmail": "client@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 10000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": %s,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """.formatted(holderName, premium.toPlainString());

        String response = mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response);
    }

    private String updateJson(long expectedVersion, String holderName, String premium) {
        return """
            {
                "expectedVersion": %d,
                "holderName": "%s",
                "holderEmail": "client@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 10000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": %s,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """.formatted(expectedVersion, holderName, premium);
    }
}
