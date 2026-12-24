package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.storage.Storage;
import com.itsmavey.guitoolkit.testing.TestScheduler;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ManagedStorageTest {

    private static final int SAVE_DELAY_TICKS = 100;

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final TestScheduler scheduler = new TestScheduler();
    private final Logger logger = Logger.getAnonymousLogger();

    @Test
    public void savesAutomaticallyAFewSecondsAfterAChange() throws IOException {
        Storage storage = Storage.of(2);
        StorageFile file = file("auto.dat");
        new ManagedStorage(storage, file, scheduler, logger);

        storage.set(0, new ItemStack(Material.DIRT, 3));
        assertFalse(file.exists());

        scheduler.ticks(SAVE_DELAY_TICKS);
        scheduler.finishAsync();

        assertTrue(file.exists());
        assertEquals(Material.DIRT, file.load()[0].getType());
    }

    @Test
    public void aSlowBackgroundWriteDoesNotReplaceANewerOne() throws IOException {
        Storage storage = Storage.of(1);
        StorageFile file = file("ordered.dat");
        ManagedStorage managed = new ManagedStorage(storage, file, scheduler, logger);

        storage.set(0, new ItemStack(Material.DIRT, 1));
        scheduler.ticks(SAVE_DELAY_TICKS);
        storage.set(0, new ItemStack(Material.STONE, 1));
        managed.save();
        scheduler.finishAsync();

        assertEquals(Material.STONE, file.load()[0].getType());
    }

    @Test
    public void severalChangesAreSavedOnce() throws IOException {
        Storage storage = Storage.of(2);
        StorageFile file = file("batched.dat");
        new ManagedStorage(storage, file, scheduler, logger);

        storage.set(0, new ItemStack(Material.DIRT, 1));
        storage.set(1, new ItemStack(Material.STONE, 1));

        assertEquals(1, scheduler.delayedTasks());
        scheduler.ticks(SAVE_DELAY_TICKS);
        scheduler.finishAsync();
        assertEquals(Material.STONE, file.load()[1].getType());
    }

    @Test
    public void savingNowCancelsTheScheduledSave() throws IOException {
        Storage storage = Storage.of(1);
        StorageFile file = file("now.dat");
        ManagedStorage managed = new ManagedStorage(storage, file, scheduler, logger);

        storage.set(0, new ItemStack(Material.DIRT, 1));
        managed.save();

        assertEquals(0, scheduler.delayedTasks());
        assertEquals(Material.DIRT, file.load()[0].getType());
    }

    @Test
    public void savingNowIncludesSilentChanges() throws IOException {
        Storage storage = Storage.of(1);
        StorageFile file = file("silent.dat");
        ManagedStorage managed = new ManagedStorage(storage, file, scheduler, logger);

        storage.silently(() -> storage.set(0, new ItemStack(Material.DIRT, 1)));
        managed.save();

        assertEquals(Material.DIRT, file.load()[0].getType());
    }

    @Test
    public void stacksThatBreakWhileEncodingAreOnlyReported() {
        StorageFile file = new StorageFile(folder.getRoot().toPath().resolve("broken.dat"), new BrokenStackCodec());
        List<String> problems = new ArrayList<>();
        logger.setFilter(record -> {
            problems.add(record.getMessage());
            return false;
        });

        new ManagedStorage(Storage.of(1), file, scheduler, logger).save();

        assertEquals(Collections.singletonList("Could not save " + file), problems);
        assertFalse(file.exists());
    }

    private StorageFile file(String name) {
        return new StorageFile(folder.getRoot().toPath().resolve(name), new FakeStackCodec());
    }

    private static final class BrokenStackCodec implements StackCodec {

        @Override
        public void write(OutputStream out, ItemStack[] stacks) {
            throw new IllegalStateException("broken item meta");
        }

        @Override
        public ItemStack[] read(InputStream in) {
            throw new UnsupportedOperationException();
        }
    }
}
