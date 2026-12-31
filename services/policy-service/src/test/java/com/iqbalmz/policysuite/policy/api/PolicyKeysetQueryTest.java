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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class PolicyKeysetQueryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE policy CASCADE");
    }

    @Test
    void afterPlan_usesCompositeIndexWithoutSort() {
        seedPolicies(1500);

        String sql = """
            SELECT id FROM policy
            WHERE created_at >= '2026-01-01T00:00:00Z'
                AND created_at < '2027-01-01T00:00:00Z'
                AND (created_at, id) < ('2026-01-01T00:20:00Z'::timestamptz, '00000000-0000-0000-0000-000000000000'::uuid)
            ORDER BY created_at DESC, id DESC
            LIMIT 20
            """;

        List<String> plan = jdbcTemplate.queryForList("EXPLAIN (ANALYZE, BUFFERS) " + sql, String.class);
        plan.forEach(System.out::println);

        assertThat(plan).anyMatch(line -> line.contains("Index Only Scan using idx_policy_created_at_id"));
        assertThat(plan).noneMatch(line -> line.contains("Seq Scan on policy"));
        assertThat(plan).noneMatch(line -> line.contains("Sort ("));
    }

    @Test
    void afterA_indexWithDeepOffset_plan() {
        seedPolicies(1500);

        // AFTER A: same SQL as Step 5.1, now with the V3 index present.
        String sql = """
                SELECT id FROM policy
                ORDER BY created_at DESC, id DESC
                LIMIT 20 OFFSET 1480
                """;

        List<String> plan = jdbcTemplate.queryForList("EXPLAIN (ANALYZE, BUFFERS) " + sql, String.class);
        plan.forEach(System.out::println);
        assertThat(plan).isNotEmpty();
    }

    @Test
    void keysetDeepPage_matchesOffsetDeepPageWithoutSkipping() throws Exception {
        seedPolicies(1500);

        String afterCreatedAt = null;
        String afterId = null;
        List<String> collectedIds = new ArrayList<>();

        // Walk 75 pages of 20 like a real client: cursor comes from the last item of each response
        for (int page = 0; page < 75; page++) {
            MockHttpServletRequestBuilder request = get("/api/policies")
                .param("limit", "20");
            
            if (afterCreatedAt != null) {
                request.param("afterCreatedAt", afterCreatedAt).param("afterId", afterId);
            }

            JsonNode body = objectMapper.readTree(mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andReturn().getResponse().getContentAsString());
            
            for (JsonNode node : body) {
                collectedIds.add(node.get("id").asString());
            }

            JsonNode last = body.get(body.size() - 1);
            afterCreatedAt = last.get("createdAt").asString();
            afterId = last.get("id").asString();
        }

        List<String> offsetIds = jdbcTemplate.queryForList(
            "SELECT id::text FROM policy ORDER BY created_at DESC, id DESC LIMIT 20 OFFSET 1480",
            String.class
        );
        assertThat(collectedIds).hasSize(1500).doesNotHaveDuplicates();
        assertThat(collectedIds.subList(1480, 1500)).containsExactlyElementsOf(offsetIds);
    }

    @Test
    void cursorRequiresBothCreatedAtAndId() throws Exception {
        mockMvc.perform(get("/api/policies")
                .param("afterCreatedAt", "2026-01-01T00:00:00Z"))
            .andExpect(status().isBadRequest());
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
                new BigDecimal("1000.00"), new BigDecimal("100.00"), "USD",
                Timestamp.from(ts), Timestamp.from(ts)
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
