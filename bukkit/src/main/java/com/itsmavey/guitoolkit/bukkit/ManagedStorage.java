package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.state.Subscription;
import com.itsmavey.guitoolkit.storage.Storage;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Writes a storage to its file some time after it changed. Snapshots are numbered, so a slow background write can never
 * replace a newer one.
 */
final class ManagedStorage {

    private static final int SAVE_DELAY_TICKS = 100;

    private final Storage storage;
    private final StorageFile file;
    private final Scheduler scheduler;
    private final Logger logger;
    private Subscription scheduledSave;
    private int lastSnapshot;
    private int lastWritten;

    ManagedStorage(Storage storage, StorageFile file, Scheduler scheduler, Logger logger) {
        this.storage = storage;
        this.file = file;
        this.scheduler = scheduler;
        this.logger = logger;
        storage.onChange(change -> saveLater());
    }

    Storage storage() {
        return storage;
    }

    void save() {
        if (scheduledSave != null) {
            scheduledSave.cancel();
            scheduledSave = null;
        }
        snapshot(Runnable::run);
    }

    private void saveLater() {
        if (scheduledSave == null) {
            scheduledSave = scheduler.later(SAVE_DELAY_TICKS, () -> {
                scheduledSave = null;
                snapshot(scheduler::async);
            });
        }
    }

    private void snapshot(Executor writer) {
        int number = ++lastSnapshot;
        try {
            byte[] encoded = file.encode(storage.contents());
            writer.execute(() -> write(number, encoded));
        } catch (IOException | RuntimeException e) {
            report(e);
        }
    }

    private synchronized void write(int number, byte[] encoded) {
        if (number < lastWritten) {
            return;
        }
        try {
            file.write(encoded);
            lastWritten = number;
        } catch (IOException e) {
            report(e);
        }
    }

    private void report(Exception failure) {
        logger.log(Level.SEVERE, "Could not save " + file, failure);
    }
}
