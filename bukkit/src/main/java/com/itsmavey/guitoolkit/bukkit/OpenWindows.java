package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.WindowSpec;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Changes the window a player has open.
 */
public interface OpenWindows {

    /**
     * Changes the title without closing the window or losing the item on the cursor. The client forgets the properties.
     */
    void title(Player viewer, WindowSpec spec, String title);

    /**
     * Like {@link #title}, but the server ignores clicks the player made before they saw the change.
     */
    void replace(Player viewer, WindowSpec spec, String title);

    /**
     * Sends one slot at once. The server itself sends a change of only the name or lore about once a second. Returns
     * false, sending nothing, when the client was sent the same stack before.
     */
    boolean send(Player viewer, int slot);

    /**
     * Sends one slot even if the client was sent the same stack before.
     */
    void sendAgain(Player viewer, int slot);

    void property(Player viewer, int id, int value);

    /**
     * The player closed a window that was shown this long ago. If their client may not have received it by then, it would
     * open the window after all, so it is told to close it.
     */
    void closeLate(Player viewer, long millisSinceShown);

    /**
     * Sends the player's own inventory, which their client may show differently after a window that covered it or after
     * clicks the server saw otherwise.
     */
    void showRealInventory(Player viewer);

    /**
     * Shows 36 stacks, three storage rows and then the hotbar, in place of the player's own inventory until the window
     * closes. The real inventory is not touched. Changes to the returned inventory are shown too.
     */
    Inventory coverPlayerInventory(Player viewer, ItemStack[] contents);
}
