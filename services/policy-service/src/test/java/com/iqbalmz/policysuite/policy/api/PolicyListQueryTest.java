package com.iqbalmz.policysuite.policy.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class PolicyListQueryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE policy CASCADE");
    }

    @Test
    void baselineOffset_returnsPage() throws Exception {
        seedPolicies(25);

        mockMvc.perform(get("/api/policies")
                .param("offset", "0")
                .param("limit", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(20));
    }

    @Test
    void beforePlan_deepOffsetScansAndSortsWholeTable() {
        seedPolicies(1500);

        String sql = """
            SELECT id FROM policy
            ORDER BY created_at DESC, id DESC
            LIMIT 20 OFFSET 1480
            """;

        List<String> plan = jdbcTemplate.queryForList("EXPLAIN (ANALYZE, BUFFERS) " + sql, String.class);
        plan.forEach(System.out::println);

        // BEFORE index: Postgres reads the table and sorts (no index on created_at yet)
        assertThat(plan).anyMatch(line -> line.contains("Seq Scan"));
    }

    private void seedPolicies(int count) {
        List<Object[]> rows = new ArrayList<>();
        List<Object[]> coverages = new ArrayList<>();
        Instant base = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < count; i++) {
            UUID policyId = UUID.randomUUID();
            Instant ts = base.plusSeconds(i);
            rows.add(new Object[]{
                policyId,
                "Holder " + i,
                "holder" + i + "@example.com",
                new BigDecimal("120.00"),
                "USD",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                "DRAFT",
                Timestamp.from(ts),
                Timestamp.from(ts),
                0L
            });
            coverages.add(new Object[]{
                UUID.randomUUID(), policyId, "FIRE",
                new BigDecimal("1000.00"), new BigDecimal("100.00"),
                "USD", Timestamp.from(ts), Timestamp.from(ts)
            });
        }

        jdbcTemplate.batchUpdate("""
            INSERT INTO policy
                (id, holder_name, holder_email, premium_amount, premium_currency,
                effective_from, effective_to, status, created_at, updated_at, version)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, rows);

        jdbcTemplate.batchUpdate("""
            INSERT INTO policy_coverage
                (id, policy_id, peril, limit_amount, deductible_amount, currency, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """, coverages);

        jdbcTemplate.execute("ANALYZE policy");
        jdbcTemplate.execute("ANALYZE policy_coverage");
    }
}
