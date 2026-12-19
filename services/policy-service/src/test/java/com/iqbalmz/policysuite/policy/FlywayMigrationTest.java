package com.iqbalmz.policysuite.policy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class FlywayMigrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres= new PostgreSQLContainer("postgres:16-alpine");

    @Autowired JdbcTemplate jdbcTemplate;

    @Test
    void flywayAppliesVersionOne() {
        Integer count = jdbcTemplate.queryForObject(
            "select count(*) from flyway_schema_history where version = '1' and success = true",
             Integer.class
        );

        assertThat(count).isEqualTo(1);
    }

    @Test
    void migrationCreatesPolicyTables() {
        List<String> tables = jdbcTemplate.queryForList(
            """
            select table_name
            from information_schema.tables
            where table_schema = 'public'
            order by table_name
            """,
            String.class
        );

        assertThat(tables).contains("policy", "policy_coverage");
    }

    @Test
    void moneyAndAuditColumnsUseExactTypes() {
        String premiumType = jdbcTemplate.queryForObject(
            """
            select data_type
            from information_schema.columns
            where table_schema = 'public'
            and table_name = 'policy'
            and column_name = 'premium_amount'
            """,
            String.class
        );

        String createdAtType = jdbcTemplate.queryForObject(
            """
            select data_type
            from information_schema.columns
            where table_schema = 'public'
            and table_name = 'policy'
            and column_name = 'created_at'
            """,
            String.class
        );

        assertThat(premiumType).isEqualTo("numeric");
        assertThat(createdAtType).isEqualTo("timestamp with time zone");
    }
}
