package com.itsmavey.gUIToolkit.Pane;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public interface GuiPanes extends InventoryHolder {
    void show(Player player);
    void refresh(int x, int y);
    void refresh();
    Inventory getInventory();
}
