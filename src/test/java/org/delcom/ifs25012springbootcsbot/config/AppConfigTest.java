package org.delcom.ifs25012springbootcsbot.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void dataSourceTrimsPrimaryValuesAndAddsHostFailoverAndSslMode() {
        try (HikariDataSource dataSource = dataSource(
                " db.internal ", " 5544 ", " catalog ", "ignored",
                " dbuser ", "ignored", " secret ")) {
            assertEquals("jdbc:postgresql://db.internal:5544,127.0.0.1:5544,localhost:5544/catalog?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("secret", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesFallbackNamesAndLoopbackDefaults() {
        try (HikariDataSource dataSource = dataSource(
                " ", "", " ", " store ", "", " user ", " ")) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/store?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("user", dataSource.getUsername());
            assertEquals("", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesConfiguredPlaceholderDefaults() {
        try (HikariDataSource dataSource = dataSource(
                "localhost", "5432", "", "pbo2026_csbot", "", "postgres", "postgres")) {
            assertEquals("jdbc:postgresql://localhost:5432,127.0.0.1:5432/pbo2026_csbot?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("postgres", dataSource.getUsername());
            assertEquals("postgres", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceTreatsNullPasswordAsEmpty() {
        try (HikariDataSource dataSource = dataSource(
                "localhost", "5432", "store", "pbo2026_csbot", "user", "postgres", null)) {
            assertEquals("", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceRequiresDatabaseName() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> dataSource("localhost", "5432", " ", " ", "user", "postgres", "postgres"));

        assertEquals("Set DB_NAME or DB_DATABASE to configure the PostgreSQL connection", exception.getMessage());
    }

    @Test
    void dataSourceRequiresUsername() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> dataSource("localhost", "5432", "store", "pbo2026_csbot", " ", " ", "postgres"));

        assertEquals("Set DB_USERNAME or DB_USER to configure the PostgreSQL connection", exception.getMessage());
    }

    private HikariDataSource dataSource(
            String host, String port, String database, String databaseAlias,
            String username, String usernameAlias, String password) {
        return (HikariDataSource) new AppConfig().dataSource(
                host, port, database, databaseAlias, username, usernameAlias, password);
    }
}
