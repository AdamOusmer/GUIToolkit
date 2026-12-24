package com.itsmavey.guitoolkit.storage;

import org.bukkit.inventory.ItemStack;

/**
 * One slot of a storage going from one stack to another. An empty slot is null.
 */
public final class Change {

    public enum Kind {
        ADD, REMOVE, SWAP
    }

    private final int slot;
    private final ItemStack before;
    private final ItemStack after;

    Change(int slot, ItemStack before, ItemStack after) {
        this.slot = slot;
        this.before = before;
        this.after = after;
    }

    public int slot() {
        return slot;
    }

    public ItemStack before() {
        return Stacks.copy(before);
    }

    public ItemStack after() {
        return Stacks.copy(after);
    }

    /**
     * SWAP when one kind of item makes way for another.
     */
    public Kind kind() {
        if (before != null && after != null && !before.isSimilar(after)) {
            return Kind.SWAP;
        }
        return amount(after) > amount(before) ? Kind.ADD : Kind.REMOVE;
    }

    /**
     * How many items came into the slot.
     */
    public int added() {
        return kind() == Kind.SWAP ? amount(after) : Math.max(0, amount(after) - amount(before));
    }

    /**
     * How many items left the slot.
     */
    public int removed() {
        return kind() == Kind.SWAP ? amount(before) : Math.max(0, amount(before) - amount(after));
    }

    private static int amount(ItemStack stack) {
        return stack == null ? 0 : stack.getAmount();
    }
}
