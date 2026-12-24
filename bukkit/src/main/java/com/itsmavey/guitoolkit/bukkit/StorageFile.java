package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.inventory.ItemStack;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * The gzip layout of one storage file: a magic number, a format version, the slot count, then the stacks.
 */
final class StorageFile {

    private static final int MAGIC = 0x47554953;
    private static final int VERSION = 1;

    private final Path path;
    private final StackCodec codec;

    StorageFile(Path path, StackCodec codec) {
        this.path = path;
        this.codec = codec;
    }

    boolean exists() {
        return Files.exists(path);
    }

    ItemStack[] load() throws IOException {
        try (InputStream rawIn = Files.newInputStream(path);
             InputStream in = new GZIPInputStream(rawIn)) {
            DataInputStream header = new DataInputStream(in);
            int magic = header.readInt();
            if (magic != MAGIC) {
                throw new IOException("bad magic number");
            }
            int version = header.readInt();
            if (version != VERSION) {
                throw new IOException("unsupported format version " + version);
            }
            int size = header.readInt();
            ItemStack[] stacks = codec.read(in);
            if (stacks.length != size) {
                throw new IOException("expected " + size + " slots, got " + stacks.length);
            }
            return stacks;
        } catch (IOException | RuntimeException e) {
            throw new IOException("Could not read " + path + ": " + e, e);
        }
    }

    byte[] encode(ItemStack[] stacks) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (OutputStream out = new GZIPOutputStream(bytes)) {
            DataOutputStream header = new DataOutputStream(out);
            header.writeInt(MAGIC);
            header.writeInt(VERSION);
            header.writeInt(stacks.length);
            codec.write(out, stacks);
        }
        return bytes.toByteArray();
    }

    void write(byte[] encoded) throws IOException {
        Path temp = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
        try {
            Files.write(temp, encoded);
            moveAtomically(temp, path);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Override
    public String toString() {
        return path.toString();
    }

    private static void moveAtomically(Path temp, Path target) throws IOException {
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
