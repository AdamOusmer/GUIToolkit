package org.bukkit.craftbukkit.v1_8_R3.inventory;

import net.minecraft.server.v1_8_R3.IInventory;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

public class CraftInventory implements Inventory {

    public CraftInventory(IInventory inventory) {
    }

    public native int getSize();

    public native int getMaxStackSize();

    public native void setMaxStackSize(int size);

    public native String getName();

    public native ItemStack getItem(int index);

    public native void setItem(int index, ItemStack stack);

    public native HashMap addItem(ItemStack... stacks);

    public native HashMap removeItem(ItemStack... stacks);

    public native ItemStack[] getContents();

    public native void setContents(ItemStack[] stacks);

    public native boolean contains(int materialId);

    public native boolean contains(Material material);

    public native boolean contains(ItemStack stack);

    public native boolean contains(int materialId, int amount);

    public native boolean contains(Material material, int amount);

    public native boolean contains(ItemStack stack, int amount);

    public native boolean containsAtLeast(ItemStack stack, int amount);

    public native HashMap all(int materialId);

    public native HashMap all(Material material);

    public native HashMap all(ItemStack stack);

    public native int first(int materialId);

    public native int first(Material material);

    public native int first(ItemStack stack);

    public native int firstEmpty();

    public native void remove(int materialId);

    public native void remove(Material material);

    public native void remove(ItemStack stack);

    public native void clear(int index);

    public native void clear();

    public native List getViewers();

    public native String getTitle();

    public native InventoryType getType();

    public native InventoryHolder getHolder();

    public native ListIterator iterator();

    public native ListIterator iterator(int index);
}
