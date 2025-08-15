package com.itsmavey.gUIToolkit.Pane;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;


public interface GuiPanes extends InventoryHolder {
    void show(Player player);
    void refresh(int x, int y);
    void refresh(int slot);
    void refresh();
    Types getType();
    Inventory getInventory();
    void onclick(Player player, ClickType clickType, int slot);
}
