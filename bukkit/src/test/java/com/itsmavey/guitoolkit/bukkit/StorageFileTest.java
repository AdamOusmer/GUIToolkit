package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class StorageFileTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void roundTripsTheStacksItWasGiven() throws IOException {
        StorageFile file = file("storage.dat");
        ItemStack[] stacks = {new ItemStack(Material.DIRT, 5), null, new ItemStack(Material.STONE, 64)};
        save(file, stacks);
        ItemStack[] loaded = file.load();
        assertEquals(3, loaded.length);
        assertEquals(Material.DIRT, loaded[0].getType());
        assertEquals(5, loaded[0].getAmount());
        assertNull(loaded[1]);
        assertEquals(Material.STONE, loaded[2].getType());
        assertEquals(64, loaded[2].getAmount());
    }

    @Test
    public void doesNotExistBeforeTheFirstSave() throws IOException {
        StorageFile file = file("missing.dat");
        assertFalse(file.exists());
        save(file, new ItemStack[]{null});
        assertTrue(file.exists());
    }

    @Test
    public void namesTheFileWhenTheMagicNumberIsWrong() throws IOException {
        Path path = path("bad-magic.dat");
        try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(path))) {
            out.write(new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        }
        try {
            new StorageFile(path, new FakeStackCodec()).load();
            fail("expected an exception");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains(path.toString()));
        }
    }

    @Test
    public void namesTheFileWhenItIsNotGzipped() throws IOException {
        Path path = path("not-gzip.dat");
        Files.write(path, new byte[]{9, 9, 9, 9});
        try {
            new StorageFile(path, new FakeStackCodec()).load();
            fail("expected an exception");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains(path.toString()));
        }
    }

    @Test
    public void namesTheReasonWhenTheFileIsEmpty() throws IOException {
        Path path = path("empty.dat");
        Files.createFile(path);
        try {
            new StorageFile(path, new FakeStackCodec()).load();
            fail("expected an exception");
        } catch (IOException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("EOFException"));
        }
    }

    @Test
    public void rejectsAnUnsupportedVersion() throws IOException {
        Path path = path("future.dat");
        StorageFile file = new StorageFile(path, new FakeStackCodec());
        save(file, new ItemStack[]{null});
        rewriteVersion(path, 99);
        try {
            file.load();
            fail("expected an exception");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("version"));
        }
    }

    @Test
    public void neverOverwritesTheFileWhenSavingFails() {
        StorageFile file = file("protected.dat");
        try {
            save(file, new ItemStack[]{new ItemStack(Material.DIRT, 1)});
            save(file, new ItemStack[]{new ItemStack(FakeStackCodec.POISONED, 1)});
            fail("expected an exception");
        } catch (IOException expected) {
            assertStillHoldsTheOriginalDirt(file);
        }
    }

    @Test
    public void leavesNoTemporaryFileBehindAfterASuccessfulSave() throws IOException {
        save(file("clean.dat"), new ItemStack[]{null});
        assertArrayEquals(new String[]{"clean.dat"}, folder.getRoot().list());
    }

    private static void assertStillHoldsTheOriginalDirt(StorageFile file) {
        try {
            ItemStack[] stillThere = file.load();
            assertEquals(1, stillThere.length);
            assertEquals(Material.DIRT, stillThere[0].getType());
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }

    private static void save(StorageFile file, ItemStack... stacks) throws IOException {
        file.write(file.encode(stacks));
    }

    private StorageFile file(String name) {
        return new StorageFile(path(name), new FakeStackCodec());
    }

    private Path path(String name) {
        return folder.getRoot().toPath().resolve(name);
    }

    private static void rewriteVersion(Path path, int version) throws IOException {
        byte[] raw;
        try (InputStream in = new GZIPInputStream(Files.newInputStream(path))) {
            raw = readAll(in);
        }
        raw[4] = (byte) (version >>> 24);
        raw[5] = (byte) (version >>> 16);
        raw[6] = (byte) (version >>> 8);
        raw[7] = (byte) version;
        try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(path))) {
            out.write(raw);
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        for (int read = in.read(chunk); read >= 0; read = in.read(chunk)) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }
}
