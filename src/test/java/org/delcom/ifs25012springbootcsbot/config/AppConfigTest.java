package org.delcom.ifs25012springbootcsbot.config;

import org.delcom.ifs25012springbootcsbot.adapter.repository.SchemaInitializer;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void dataSourceTrimsPrimaryValuesAndAddsHostFailoverAndSslMode() {
        try (HikariDataSource dataSource = dataSource(
                "", " db.internal ", " 5544 ", " catalog ", "ignored",
                " dbuser ", "ignored", " test-only-db-password ")) {
            assertEquals("jdbc:postgresql://db.internal:5544,127.0.0.1:5544,localhost:5544/catalog?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("test-only-db-password", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesFallbackNamesAndLoopbackDefaults() {
        try (HikariDataSource dataSource = dataSource(
                "", " ", "", " ", " store ", "", " user ", " test-dummy-password ")) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/store?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("user", dataSource.getUsername());
            assertEquals("test-dummy-password", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesConfiguredPlaceholderDefaults() {
        try (HikariDataSource dataSource = dataSource(
                "", null, "5432", "", "pbo2026_csbot", "", "", "test-db-password")) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/pbo2026_csbot?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("postgres", dataSource.getUsername());
            assertEquals("test-db-password", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceTrimsPasswordFromConfiguration() {
        try (HikariDataSource dataSource = dataSource(
                "", "localhost", "5432", "store", "pbo2026_csbot",
                "user", "postgres", " test-password ")) {
            assertEquals("test-password", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesDbUrlAndH2DefaultsWithoutPostgresSettings() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:db_url_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
        try (HikariDataSource dataSource = dataSource(
                jdbcUrl, "ignored", "invalid", "", "", "", "", "test-h2-password")) {
            assertEquals(jdbcUrl, dataSource.getJdbcUrl());
            assertEquals("sa", dataSource.getUsername());
            assertEquals("test-h2-password", dataSource.getPassword());

            SchemaInitializer.initialize(dataSource);
            try (Connection connection = dataSource.getConnection()) {
                assertEquals("H2", connection.getMetaData().getDatabaseProductName());
            }
        }
    }

    @Test
    void dataSourceUsesCustomDbUrlAndExplicitCredentialsDirectly() {
        String jdbcUrl = "jdbc:postgresql://db.internal:5440/custom?sslmode=require";
        try (HikariDataSource dataSource = dataSource(
                jdbcUrl, "", "", "", "", " dbuser ", "ignored", " test-db-url-password ")) {
            assertEquals(jdbcUrl, dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("test-db-url-password", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceRequiresDatabaseNameWhenDbUrlIsNotSet() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> dataSource("", "localhost", "5432", " ", " ", "user", "postgres", "test-password"));

        assertEquals("Set DB_NAME or DB_DATABASE to configure the PostgreSQL connection", exception.getMessage());
    }

    @Test
    void dataSourceDefaultsPostgresCredentialsWhenUnspecified() {
        try (HikariDataSource dataSource = dataSource(
                "", "localhost", "5432", "store", "pbo2026_csbot", "", "", "test-db-password")) {
            assertEquals("postgres", dataSource.getUsername());
            assertEquals("test-db-password", dataSource.getPassword());
        }
    }

    private HikariDataSource dataSource(
            String jdbcUrl, String host, String port, String database, String databaseAlias,
            String username, String usernameAlias, String password) {
        return (HikariDataSource) new AppConfig().dataSource(
                jdbcUrl, host, port, database, databaseAlias, username, usernameAlias, password);
    }
}
