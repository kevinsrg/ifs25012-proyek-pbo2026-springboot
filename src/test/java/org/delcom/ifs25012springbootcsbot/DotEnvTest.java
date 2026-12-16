package org.delcom.ifs25012springbootcsbot;

import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

class DotEnvTest {
    @Test
    void readsValidValuesAndRespectsEnvironmentAndExistingProperties() {
        String oldQuoted = System.getProperty("COVERAGE_DOTENV_QUOTED");
        String oldSingle = System.getProperty("COVERAGE_DOTENV_SINGLE");
        String oldPlain = System.getProperty("COVERAGE_DOTENV_PLAIN");
        String oldEnvironment = System.getProperty("COVERAGE_DOTENV_ENV");
        String oldExisting = System.getProperty("COVERAGE_DOTENV_EXISTING");
        String oldShort = System.getProperty("COVERAGE_DOTENV_SHORT");
        String oldUnmatched = System.getProperty("COVERAGE_DOTENV_UNMATCHED");
        String oldUnmatchedDouble = System.getProperty("COVERAGE_DOTENV_UNMATCHED_DOUBLE");
        try {
            System.clearProperty("COVERAGE_DOTENV_QUOTED");
            System.clearProperty("COVERAGE_DOTENV_PLAIN");
            System.setProperty("COVERAGE_DOTENV_ENV", "existing");
            System.setProperty("COVERAGE_DOTENV_EXISTING", "preserved");
            DotEnv.load(Path.of("src", "test", "resources", "coverage.env"),
                    key -> key.equals("COVERAGE_DOTENV_ENV"));
            assertEquals("quoted value", System.getProperty("COVERAGE_DOTENV_QUOTED"));
            assertEquals("single value", System.getProperty("COVERAGE_DOTENV_SINGLE"));
            assertEquals("plain=value", System.getProperty("COVERAGE_DOTENV_PLAIN"));
            assertEquals("existing", System.getProperty("COVERAGE_DOTENV_ENV"));
            assertEquals("preserved", System.getProperty("COVERAGE_DOTENV_EXISTING"));
        } finally {
            restore("COVERAGE_DOTENV_QUOTED", oldQuoted);
            restore("COVERAGE_DOTENV_SINGLE", oldSingle);
            restore("COVERAGE_DOTENV_PLAIN", oldPlain);
            restore("COVERAGE_DOTENV_ENV", oldEnvironment);
            restore("COVERAGE_DOTENV_EXISTING", oldExisting);
            restore("COVERAGE_DOTENV_SHORT", oldShort);
            restore("COVERAGE_DOTENV_UNMATCHED", oldUnmatched);
            restore("COVERAGE_DOTENV_UNMATCHED_DOUBLE", oldUnmatchedDouble);
        }
    }

    @Test
    void publicLoaderUsesEnvironmentWithoutReadingTheRealEnvFile() {
        String environmentKey = System.getenv().keySet().iterator().next();
        String missingEnvironmentKey = "COPILOT_COVERAGE_ENV_ABSENT_" + java.util.UUID.randomUUID();
        String previousValue = System.getProperty(missingEnvironmentKey);
        try (var files = mockStatic(Files.class)) {
            files.when(() -> Files.exists(Path.of(".env"))).thenReturn(true);
            files.when(() -> Files.readAllLines(Path.of(".env")))
                    .thenReturn(List.of(environmentKey + "=ignored", missingEnvironmentKey + "=loaded"));
            assertDoesNotThrow(() -> DotEnv.load());
            assertEquals("loaded", System.getProperty(missingEnvironmentKey));
        } finally {
            restore(missingEnvironmentKey, previousValue);
        }
    }

    @Test
    void ignoresMissingFilesAndWrapsReadFailures() {
        assertDoesNotThrow(() -> DotEnv.load(Path.of("src", "test", "resources", "missing.env"), key -> false));
        assertThrows(UncheckedIOException.class, () -> DotEnv.load(Path.of("src", "test", "resources"), key -> false));
    }

    private static void restore(String key, String value) {
        if (value == null) System.clearProperty(key); else System.setProperty(key, value);
    }
}
