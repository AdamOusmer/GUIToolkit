package com.itsmavey.gUIToolkit.Pane;

import com.itsmavey.gUIToolkit.Elements.Icon;
import com.itsmavey.gUIToolkit.Elements.Button;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;

public class SubPane implements GuiPanes {

    private final Pane parentPane;
    private final Pane childPane;

    private static final String base64 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODE2ZWEzNGE2YTZlYzVjMDUxZTY5MzJmMWM0NzFiNzAxMmIyOThkMzhkMTc5ZjFiNDg3YzQxM2Y1MTk1OWNkNCJ9fX0=";
    private static final Icon icon = new Icon("Retour", null, Icon.getHead(base64));


    public SubPane(Pane parentPane, Pane childPane) {
        if (parentPane == null || childPane == null) {
            throw new IllegalArgumentException("Parent and child panes cannot be null.");
        }

        this.parentPane = parentPane;
        this.childPane = childPane;

        Types type = childPane.getType();

        Button backButton = new Button(SubPane.icon, type.getRows() - 1 / 2, type.getColumns() - 1, (player, clickType) -> {
            this.parentPane.show(player);
        });

        this.childPane.addElement(backButton);
    }


    @Override
    public void show(Player player) {
        this.childPane.show(player);
    }

    @Override
    public void refresh(int x, int y) {
        this.childPane.refresh(x, y);
    }

    @Override
    public void refresh(int slot) {
        this.childPane.refresh(slot);
    }

    @Override
    public void refresh() {
        this.childPane.refresh();
    }

    @Override
    public Types getType() {
        return null;
    }

    @Override
    public Inventory getInventory() {
        return this.childPane.getInventory();
    }

    @Override
    public void onclick(Player player, ClickType clickType, int slot) {
        this.childPane.onclick(player, clickType, slot);
    }
}
