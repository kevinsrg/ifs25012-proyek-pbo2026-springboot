package org.delcom.ifs25012springbootcsbot.adapter.storage;

import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    private final Path root = Path.of("target", "coverage-storage");

    @Test
    void savesAllowedExtensionsAndRejectsUnsupportedOrOversizedFiles() throws Exception {
        removeRoot();
        try {
            FileStorage storage = new FileStorage(root.toString());
            assertTrue(storage.root().isAbsolute());
            for (String extension : new String[]{"PNG", "jpg", "jpeg", "gif", "webp"}) {
                String saved = storage.save("image." + extension, new byte[]{1, 2, 3});
                assertTrue(Files.exists(storage.root().resolve(saved)));
            }
            assertThrows(ValidationException.class, () -> storage.save(null, new byte[1]));
            assertThrows(ValidationException.class, () -> storage.save("image.svg", new byte[1]));
            assertThrows(ValidationException.class, () -> storage.save("large.jpg", new byte[2_000_001]));
            assertDoesNotThrow(() -> storage.save("limit.webp", new byte[2_000_000]));
        } finally {
            removeRoot();
        }
    }

    @Test
    void reportsDirectoryCreationFailure() throws IOException {
        Path blocker = Path.of("target", "storage-blocker");
        Files.createDirectories(blocker.getParent());
        Files.writeString(blocker, "file");
        try {
            assertThrows(java.io.UncheckedIOException.class,
                    () -> new FileStorage(blocker.resolve("child").toString()));
        } finally {
            Files.deleteIfExists(blocker);
        }
    }

    @Test
    void wrapsFailuresWhileWritingTheUploadedFile() throws Exception {
        removeRoot();
        try {
            FileStorage storage = new FileStorage(root.toString(), (path, data) -> {
                throw new IOException("disk unavailable");
            });
            assertEquals("Gagal menyimpan file",
                    assertThrows(DomainException.class, () -> storage.save("image.png", new byte[]{1})).getMessage());
        } finally {
            removeRoot();
        }
    }

    private void removeRoot() throws IOException {
        if (Files.exists(root)) {
            try (var paths = Files.walk(root)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (IOException e) { throw new RuntimeException(e); }
                });
            }
        }
    }
}
