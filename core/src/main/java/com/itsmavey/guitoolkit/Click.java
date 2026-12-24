package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.storage.Stacks;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;

public final class Click {

    private final MenuView view;
    private final int slot;
    private final ClickType type;
    private final InventoryAction action;
    private final int hotbarButton;

    Click(MenuView view, int slot, ClickType type, InventoryAction action, int hotbarButton) {
        this.view = view;
        this.slot = slot;
        this.type = type;
        this.action = action;
        this.hotbarButton = hotbarButton;
    }

    public MenuView view() {
        return view;
    }

    public Player player() {
        return view.viewer();
    }

    /**
     * The slot in the window. The player's own inventory follows the menu's slots: three storage rows, then the hotbar.
     */
    public int slot() {
        return slot;
    }

    public ClickType type() {
        return type;
    }

    public InventoryAction action() {
        return action;
    }

    /**
     * The hotbar slot from 0 to 8 for a NUMBER_KEY click, and -1 otherwise.
     */
    public int hotbarButton() {
        return hotbarButton;
    }

    public boolean isLeft() {
        return type.isLeftClick();
    }

    public boolean isRight() {
        return type.isRightClick();
    }

    public boolean isShift() {
        return type.isShiftClick();
    }

    public boolean isOutside() {
        return slot < 0;
    }

    /**
     * False in a menu that covers the player's inventory, because every slot is the menu's own there.
     */
    public boolean isInPlayerInventory() {
        return view.isPlayerSlot(slot);
    }

    /**
     * The player's own item under this click, or null when the click was not on one.
     */
    public ItemStack playerItem() {
        return isInPlayerInventory() ? new PlayerSlot(player(), slot - view.windowSize()).get() : null;
    }

    public ItemStack cursor() {
        return Stacks.copy(player().getItemOnCursor());
    }
}
