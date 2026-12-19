package com.iqbalmz.policysuite.policy.repo;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@DataJpaTest
@Testcontainers
class PolicyJpaRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    PolicyJpaRepository repository;

    @Test
    void savesAndLoadsPolicy() {
        Instant now = Instant.now();
        UUID policyId = UUID.randomUUID();
        PolicyJpaEntity entity = new PolicyJpaEntity(
            policyId,
            "Jane Doe",
            "jane.doe@example.com",
            new BigDecimal("120.00"),
            "USD",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
            "DRAFT",
            now,
            now
        );
        entity.addCoverage(new PolicyCoverageJpaEntity(
            UUID.randomUUID(),
            "COLLISION",
            new BigDecimal("10000.00"),
            new BigDecimal("500.00"),
            "USD",
            now,
            now
        ));

        repository.saveAndFlush(entity);

        PolicyJpaEntity found = repository.findById(policyId).orElseThrow();
        assertThat(found.getHolderName()).isEqualTo("Jane Doe");
        assertThat(found.getPremiumAmount()).isEqualByComparingTo("120.00");
        assertThat(found.getCoverages()).hasSize(1);
        assertThat(found.getCoverages().get(0).getPeril()).isEqualTo("COLLISION");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }
}
