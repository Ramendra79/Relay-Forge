package com.relayforge;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.relayforge.support.IntegrationTest;

@IntegrationTest
class DatabaseConnectivityIT {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void usesHikariConnectionPool() {
        assertThat(dataSource).isInstanceOf(HikariDataSource.class);
        assertThat(((HikariDataSource) dataSource).getPoolName()).isEqualTo("relayforge-db");
    }

    @Test
    void connectsToPostgres() {
        String version = jdbcTemplate.queryForObject("SELECT version()", String.class);
        assertThat(version).startsWith("PostgreSQL");
    }

    @Test
    void flywayAppliedBaselineMigration() {
        Integer applied = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success", Integer.class);
        assertThat(applied).isEqualTo(1);
    }

    @Test
    void sessionTimeZoneIsUtc() {
        String timeZone = jdbcTemplate.queryForObject("SHOW TIME ZONE", String.class);
        assertThat(timeZone).isIn("UTC", "Etc/UTC");
    }
}
