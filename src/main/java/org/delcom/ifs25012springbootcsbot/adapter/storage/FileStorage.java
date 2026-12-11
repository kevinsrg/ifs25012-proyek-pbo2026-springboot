package org.delcom.ifs25012springbootcsbot.adapter.storage;

import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

public class FileStorage {
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");
    private final Path root;
    private final Writer writer;

    public FileStorage(String dir) {
        this(dir, Files::write);
    }

    FileStorage(String dir, Writer writer) {
        this.root = Path.of(dir).toAbsolutePath();
        this.writer = writer;
        try { Files.createDirectories(root); } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    public Path root() { return root; }

    /** Mengembalikan nama file (UUID + ekstensi); URL publik = /uploads/{nama}. */
    public String save(String originalName, byte[] data) throws DomainException {
        String name = originalName == null ? "" : originalName;
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) throw new ValidationException("Format gambar harus png/jpg/gif/webp");
        if (data.length > 2_000_000) throw new ValidationException("Ukuran gambar maksimal 2 MB");
        String file = UUID.randomUUID() + "." + ext;
        try { writer.write(root.resolve(file), data); }
        catch (IOException e) { throw new DomainException("Gagal menyimpan file"); }
        return file;
    }

    @FunctionalInterface
    interface Writer {
        void write(Path path, byte[] data) throws IOException;
    }
}
