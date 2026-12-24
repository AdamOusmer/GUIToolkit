package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.WindowSpec;
import com.itsmavey.guitoolkit.platform.WindowType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class BukkitWindow extends ServerWindow {

    private static final Map<WindowType, InventoryType> TYPES = new LinkedHashMap<>();

    static {
        TYPES.put(WindowType.CHEST, InventoryType.CHEST);
        TYPES.put(WindowType.HOPPER, InventoryType.HOPPER);
        TYPES.put(WindowType.DISPENSER, InventoryType.DISPENSER);
        // CraftBukkit opens a DROPPER without any slots. The client draws both windows the same way.
        TYPES.put(WindowType.DROPPER, InventoryType.DISPENSER);
        TYPES.put(WindowType.FURNACE, InventoryType.FURNACE);
        TYPES.put(WindowType.BREWING_STAND, InventoryType.BREWING);
        TYPES.put(WindowType.WORKBENCH, InventoryType.WORKBENCH);
    }

    private final WindowSpec spec;
    private Inventory inventory;

    BukkitWindow(Player viewer, WindowSpec spec, OpenWindows openWindows) {
        super(viewer, spec, openWindows);
        this.spec = spec;
        this.inventory = create(spec.title());
    }

    static Set<WindowType> types() {
        return Collections.unmodifiableSet(TYPES.keySet());
    }

    @Override
    protected void show(String title) {
        if (!title.equals(inventory.getTitle())) {
            Inventory renamed = create(title);
            renamed.setContents(inventory.getContents());
            inventory = renamed;
        }
        viewer().openInventory(inventory);
    }

    @Override
    protected boolean swap(ServerWindow other) {
        if (!(other instanceof BukkitWindow)) {
            return false;
        }
        BukkitWindow that = (BukkitWindow) other;
        ItemStack[] own = inventory.getContents();
        Inventory freed = inventory;
        inventory = that.inventory;
        that.inventory = freed;
        freed.setContents(inventory.getContents());
        inventory.setContents(own);
        return true;
    }

    @Override
    protected void draw(int slot, ItemStack stack) {
        inventory.setItem(slot, stack);
    }

    @Override
    public boolean isOpen() {
        return viewer().getOpenInventory().getTopInventory().equals(inventory);
    }

    private Inventory create(String title) {
        return spec.type() == WindowType.CHEST
                ? Bukkit.createInventory(null, spec.size(), title)
                : Bukkit.createInventory(null, TYPES.get(spec.type()), title);
    }
}
