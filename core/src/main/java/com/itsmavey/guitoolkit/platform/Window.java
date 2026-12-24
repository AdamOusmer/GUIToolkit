package com.itsmavey.guitoolkit.platform;

import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * One player's window. Slots, title and properties set while it is closed are used the next time it opens.
 */
public interface Window {

    void open();

    /**
     * Shows this window in place of another one the player has open, without closing it. Clicks on the other window that
     * are still on their way must not reach this one. Returns false, changing nothing, when their shapes differ.
     */
    default boolean replace(Window open) {
        return false;
    }

    boolean isOpen();

    /**
     * An open window shows the change at once. Must not keep or change the given stack. Null empties the slot.
     */
    void slot(int slot, ItemStack stack);

    /**
     * Changes the title of an open window without closing it.
     */
    void title(String title);

    void property(int id, int value);

    /**
     * Sends everything an open window shows again, because the client may show something else by now.
     */
    default void resend() {
    }

    /**
     * Called when the player leaves this window, before or after it disappears from their screen.
     */
    default void closed() {
    }

    default void trades(List<Trade> trades) {
        throw new UnsupportedOperationException("This window has no trades");
    }
}
