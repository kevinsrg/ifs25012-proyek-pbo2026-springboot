package org.delcom.ifs25012springbootcsbot.config;

import org.delcom.ifs25012springbootcsbot.adapter.repository.SchemaInitializer;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void dataSourceTrimsPrimaryValuesAndAddsHostFailoverAndSslMode() {
        MockEnvironment environment = new MockEnvironment().withProperty("DB_PASSWORD", " secret ");
        try (HikariDataSource dataSource = dataSource(
                "", " db.internal ", " 5544 ", " catalog ", "ignored",
                " dbuser ", "ignored", " secret ", environment)) {
            assertEquals("jdbc:postgresql://db.internal:5544,127.0.0.1:5544,localhost:5544/catalog?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("secret", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesFallbackNamesAndLoopbackDefaults() {
        MockEnvironment environment = new MockEnvironment().withProperty("DB_PASSWORD", " ");
        try (HikariDataSource dataSource = dataSource(
                "", " ", "", " ", " store ", "", " user ", " ", environment)) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/store?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("user", dataSource.getUsername());
            assertEquals("", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesConfiguredPlaceholderDefaults() {
        try (HikariDataSource dataSource = dataSource(
                "", "localhost", "5432", "", "pbo2026_csbot", "", "", "")) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/pbo2026_csbot?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("postgres", dataSource.getUsername());
            assertEquals("postgres", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceTreatsNullPasswordAsEmpty() {
        MockEnvironment environment = new MockEnvironment().withProperty("DB_PASSWORD", "");
        try (HikariDataSource dataSource = dataSource(
                "", "localhost", "5432", "store", "pbo2026_csbot", "user", "postgres", null, environment)) {
            assertEquals("", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesDbUrlAndH2DefaultsWithoutPostgresSettings() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:db_url_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
        try (HikariDataSource dataSource = dataSource(
                jdbcUrl, "ignored", "invalid", "", "", "", "", "", new MockEnvironment())) {
            assertEquals(jdbcUrl, dataSource.getJdbcUrl());
            assertEquals("sa", dataSource.getUsername());
            assertEquals("", dataSource.getPassword());

            SchemaInitializer.initialize(dataSource);
            try (Connection connection = dataSource.getConnection()) {
                assertEquals("H2", connection.getMetaData().getDatabaseProductName());
            }
        }
    }

    @Test
    void dataSourceUsesCustomDbUrlAndExplicitCredentialsDirectly() {
        String jdbcUrl = "jdbc:postgresql://db.internal:5440/custom?sslmode=require";
        MockEnvironment environment = new MockEnvironment().withProperty("DB_PASSWORD", " db-secret ");
        try (HikariDataSource dataSource = dataSource(
                jdbcUrl, "", "", "", "", " dbuser ", "ignored", "db-secret", environment)) {
            assertEquals(jdbcUrl, dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("db-secret", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceRequiresDatabaseNameWhenDbUrlIsNotSet() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> dataSource("", "localhost", "5432", " ", " ", "user", "postgres", "postgres"));

        assertEquals("Set DB_NAME or DB_DATABASE to configure the PostgreSQL connection", exception.getMessage());
    }

    @Test
    void dataSourceDefaultsPostgresCredentialsWhenUnspecified() {
        try (HikariDataSource dataSource = dataSource(
                "", "localhost", "5432", "store", "pbo2026_csbot", "", "", "")) {
            assertEquals("postgres", dataSource.getUsername());
            assertEquals("postgres", dataSource.getPassword());
        }
    }

    private HikariDataSource dataSource(
            String jdbcUrl, String host, String port, String database, String databaseAlias,
            String username, String usernameAlias, String password) {
        return dataSource(jdbcUrl, host, port, database, databaseAlias,
                username, usernameAlias, password, new MockEnvironment());
    }

    private HikariDataSource dataSource(
            String jdbcUrl, String host, String port, String database, String databaseAlias,
            String username, String usernameAlias, String password, Environment environment) {
        return (HikariDataSource) new AppConfig().dataSource(
                jdbcUrl, host, port, database, databaseAlias, username, usernameAlias, password, environment);
    }
}
