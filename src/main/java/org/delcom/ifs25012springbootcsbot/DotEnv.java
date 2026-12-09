package org.delcom.ifs25012springbootcsbot;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Memuat file .env ke System properties sebelum Spring Boot start. */
public final class DotEnv {
    private DotEnv() {}

    public static void load() {
        Path p = Path.of(".env");
        if (!Files.exists(p)) return;
        try {
            for (String line : Files.readAllLines(p)) {
                String l = line.trim();
                int i = l.indexOf('=');
                if (l.isEmpty() || l.startsWith("#") || i < 1) continue;
                String k = l.substring(0, i).trim(), v = l.substring(i + 1).trim();
                if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\""))
                        || (v.startsWith("'") && v.endsWith("'")))) {
                    v = v.substring(1, v.length() - 1).trim();
                }
                if (System.getenv(k) == null && System.getProperty(k) == null) System.setProperty(k, v);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
