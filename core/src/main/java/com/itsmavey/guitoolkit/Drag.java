package com.itsmavey.guitoolkit;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.DragType;

import java.util.Collections;
import java.util.Set;

/**
 * One side of a drag. A drag that crosses the menu and the player's inventory is reported once for each.
 */
public final class Drag {

    private final MenuView view;
    private final Set<Integer> slots;
    private final DragType type;
    private final boolean inPlayerInventory;

    Drag(MenuView view, Set<Integer> slots, DragType type, boolean inPlayerInventory) {
        this.view = view;
        this.slots = Collections.unmodifiableSet(slots);
        this.type = type;
        this.inPlayerInventory = inPlayerInventory;
    }

    public MenuView view() {
        return view;
    }

    public Player player() {
        return view.viewer();
    }

    public Set<Integer> slots() {
        return slots;
    }

    public DragType type() {
        return type;
    }

    public boolean isInPlayerInventory() {
        return inPlayerInventory;
    }
}
