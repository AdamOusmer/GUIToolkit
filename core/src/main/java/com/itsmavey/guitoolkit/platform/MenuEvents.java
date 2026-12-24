package com.itsmavey.guitoolkit.platform;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;

import java.util.Set;

/**
 * What the server tells the menu engine. Every method runs on the main thread and does nothing for players without a menu.
 */
public interface MenuEvents {

    /**
     * Returns true when the server must cancel the click. A negative slot means the player clicked outside the window.
     */
    boolean click(Player player, int slot, ClickType type, InventoryAction action, int hotbarButton);

    /**
     * Returns true when the server must cancel the drag.
     */
    boolean drag(Player player, Set<Integer> slots, DragType type);

    void closed(Player player);

    /**
     * The player was teleported or is getting another window.
     */
    void interrupted(Player player);

    /**
     * The player died and dropped their inventory. The server closes their window next.
     */
    void died(Player player);

    void quit(Player player);
}
