package com.itsmavey.GUIToolkit.Pane;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;

public class MultiPanes implements GuiPanes {

    private int currentPane = 0;
    private final Types type;
    private final ArrayList<GuiPanes> panes = new ArrayList<>();

    public MultiPanes(Types type) {
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null.");
        }

        this.type = type;

    }

    public void addPane(GuiPanes pane) {
        if (pane == null) {
            throw new IllegalArgumentException("Pane cannot be null.");
        }

        this.panes.add(pane);
    }

    public void removePane(GuiPanes pane) {
        if (pane == null) {
            throw new IllegalArgumentException("Pane cannot be null.");
        }

        this.panes.remove(pane);
    }

    @Override
    public void show(Player player) {

    }

    @Override
    public void refresh() {
        GuiPanes pane = this.panes.get(currentPane);

        if (pane == null) {
            throw new IllegalArgumentException("No pane exists at the current index.");
        }

        pane.refresh();
    }

    @Override
    public Inventory getInventory() {
        return null;
    }

    @Override
    public Types getType() {
        return this.type;
    }

    @Override
    public void onclick(Player player, ClickType clickType, int slot) {
        if (slot < 0 || slot >= this.panes.size()) {
            throw new IllegalArgumentException("Slot is out of bounds for the panes list.");
        }

        GuiPanes pane = this.panes.get(currentPane);

        if (pane == null) {
            throw new IllegalArgumentException("No pane exists at this slot.");
        }

        pane.onclick(player, clickType, slot);

    }
}
