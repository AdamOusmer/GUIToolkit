package com.itsmavey.guitoolkit.testing;

import org.bukkit.Material;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * An inventory that copies stacks in and out like the server does.
 */
public final class TestInventory {

    private final ItemStack[] stacks;
    private final InventoryType type;
    private final InventoryHolder holder;

    private TestInventory(int size, InventoryType type, InventoryHolder holder) {
        this.stacks = new ItemStack[size];
        this.type = type;
        this.holder = holder;
    }

    public static Inventory chest(int size) {
        return Stub.of(Inventory.class, new TestInventory(size, InventoryType.CHEST, null));
    }

    /**
     * The inventory of a cart, which is gone once the flag is set.
     */
    public static Inventory chest(int size, boolean[] broken) {
        StorageMinecart cart = Stub.of(StorageMinecart.class, new Object() {
            public boolean isValid() {
                return !broken[0];
            }
        });
        return Stub.of(Inventory.class, new TestInventory(size, InventoryType.CHEST, cart));
    }

    static PlayerInventory player() {
        return Stub.of(PlayerInventory.class, new TestInventory(40, InventoryType.PLAYER, null));
    }

    public InventoryHolder getHolder() {
        return holder;
    }

    public int getSize() {
        return stacks.length;
    }

    public InventoryType getType() {
        return type;
    }

    public ItemStack getItem(int slot) {
        return stacks[slot] == null ? null : stacks[slot].clone();
    }

    public void setItem(int slot, ItemStack stack) {
        stacks[slot] = stack == null || stack.getType() == Material.AIR ? null : stack.clone();
    }

    public ItemStack[] getContents() {
        ItemStack[] copy = new ItemStack[stacks.length];
        for (int slot = 0; slot < copy.length; slot++) {
            copy[slot] = getItem(slot);
        }
        return copy;
    }

    public void setContents(ItemStack[] contents) {
        clear();
        for (int slot = 0; slot < contents.length; slot++) {
            setItem(slot, contents[slot]);
        }
    }

    public void clear() {
        for (int slot = 0; slot < stacks.length; slot++) {
            stacks[slot] = null;
        }
    }
}
