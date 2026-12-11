package org.delcom.ifs25012springbootcsbot.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void dataSourceTrimsPrimaryValuesAndAddsHostFailoverAndSslMode() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_HOST", " db.internal ")
                .withProperty("DB_PORT", " 5544 ")
                .withProperty("DB_NAME", " catalog ")
                .withProperty("DB_DATABASE", "ignored")
                .withProperty("DB_USERNAME", " dbuser ")
                .withProperty("DB_USER", "ignored")
                .withProperty("DB_PASSWORD", " secret ");

        try (HikariDataSource dataSource = (HikariDataSource) new AppConfig().dataSource(environment)) {
            assertEquals("jdbc:postgresql://db.internal:5544,127.0.0.1:5544,localhost:5544/catalog?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("dbuser", dataSource.getUsername());
            assertEquals("secret", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceUsesFallbackNamesAndLoopbackDefaults() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_HOST", " ")
                .withProperty("DB_PORT", "")
                .withProperty("DB_NAME", " ")
                .withProperty("DB_DATABASE", " store ")
                .withProperty("DB_USERNAME", "")
                .withProperty("DB_USER", " user ")
                .withProperty("DB_PASSWORD", " ");

        try (HikariDataSource dataSource = (HikariDataSource) new AppConfig().dataSource(environment)) {
            assertEquals("jdbc:postgresql://127.0.0.1:5432,localhost:5432/store?sslmode=disable",
                    dataSource.getJdbcUrl());
            assertEquals("user", dataSource.getUsername());
            assertEquals("", dataSource.getPassword());
        }
    }

    @Test
    void dataSourceRequiresDatabaseName() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_USERNAME", "user");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> new AppConfig().dataSource(environment));

        assertEquals("Set DB_NAME or DB_DATABASE to configure the PostgreSQL connection", exception.getMessage());
    }

    @Test
    void dataSourceRequiresUsername() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DB_NAME", "store");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> new AppConfig().dataSource(environment));

        assertEquals("Set DB_USERNAME or DB_USER to configure the PostgreSQL connection", exception.getMessage());
    }
}
