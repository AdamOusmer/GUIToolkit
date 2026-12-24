package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Keeps {@link Storage}s in a folder, one file each. Changes are saved in the background a few seconds later, and
 * everything is saved when the plugin is disabled. Main thread only.
 */
public final class StorageFolder implements Listener {

    private final Plugin plugin;
    private final Path folder;
    private final Scheduler scheduler;
    private final StackCodec codec = new BukkitStackCodec();
    private final Map<String, ManagedStorage> open = new HashMap<>();
    private boolean closed;

    private StorageFolder(Plugin plugin, Path folder, Scheduler scheduler) {
        this.plugin = plugin;
        this.folder = folder;
        this.scheduler = scheduler;
    }

    public static StorageFolder open(Plugin plugin, Path folder, Scheduler scheduler) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(scheduler, "scheduler");
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create " + folder, e);
        }
        StorageFolder storageFolder = new StorageFolder(plugin, folder, scheduler);
        Bukkit.getPluginManager().registerEvents(storageFolder, plugin);
        return storageFolder;
    }

    /**
     * Resizes a storage that exists with another size, which fails while the slots to remove still hold items.
     */
    public Storage storage(String id, int size) {
        if (closed) {
            throw new IllegalStateException("This storage folder is closed");
        }
        Storage storage = open.computeIfAbsent(id, key -> create(key, size)).storage();
        if (storage.size() != size) {
            storage.resize(size);
        }
        return storage;
    }

    /**
     * Saves one storage now. Silent changes are otherwise only saved with the next ordinary change or on closing.
     */
    public void save(String id) {
        ManagedStorage managed = open.get(id);
        if (managed == null) {
            throw new IllegalArgumentException("No storage named " + id + " is open");
        }
        managed.save();
    }

    /**
     * Saves everything. No storage can be opened afterwards.
     */
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        open.values().forEach(ManagedStorage::save);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    void onPluginDisable(PluginDisableEvent event) {
        if (event.getPlugin() == plugin) {
            close();
        }
    }

    private ManagedStorage create(String id, int size) {
        StorageFile file = new StorageFile(folder.resolve(StorageId.fileName(id)), codec);
        return new ManagedStorage(load(file, size), file, scheduler, plugin.getLogger());
    }

    private Storage load(StorageFile file, int size) {
        if (!file.exists()) {
            return Storage.of(size);
        }
        try {
            return Storage.of(file.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
