package com.itsmavey.guitoolkit.storage;

import org.bukkit.inventory.ItemStack;

/**
 * One place that can hold a stack. An empty slot returns null.
 */
public interface StackSlot {

    ItemStack get();

    /**
     * Returns false, leaving the slot untouched, when the change was refused.
     */
    boolean set(ItemStack stack);

    default boolean accepts(ItemStack stack) {
        return true;
    }

    default boolean releases(ItemStack stack) {
        return true;
    }

    default int limit(ItemStack stack) {
        return stack.getMaxStackSize();
    }
}
