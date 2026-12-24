package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.bukkit.StorageFolder;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public class SavedStoragesOnTheServerTest extends ServerTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void aSavedStorageComesBackFromDisk() {
        ItemStack named = menus.stack(Item.of(Material.STONE, "&aNamed"));
        StorageFolder saved = openFolder();
        saved.storage("chest", 9).set(3, named);
        saved.close();

        Storage loaded = openFolder().storage("chest", 18);

        assertEquals(18, loaded.size());
        assertEquals(named, loaded.get(3));
    }

    @Test
    public void anOpenStorageGrowsToTheSizeAskedFor() {
        StorageFolder storages = openFolder();
        Storage vault = storages.storage("vault", 9);

        assertSame(vault, storages.storage("vault", 18));
        assertEquals(18, vault.size());
    }

    @Test
    public void aMissingIdIsNamed() {
        StorageFolder storages = openFolder();
        try {
            storages.storage(null, 9);
        } catch (NullPointerException e) {
            assertEquals("id", e.getMessage());
            return;
        }
        fail("Expected a missing id to be refused");
    }

    private StorageFolder openFolder() {
        return StorageFolder.open(server.plugin(), folder.getRoot().toPath(), menus.scheduler());
    }
}
