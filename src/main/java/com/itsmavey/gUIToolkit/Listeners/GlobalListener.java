package com.itsmavey.gUIToolkit.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import com.itsmavey.gUIToolkit.Pane.GuiPanes;

public class GlobalListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event){

        if (event.getClickedInventory() == null) return;

        if (!(event.getWhoClicked() instanceof Player)) return;

        boolean isGuiItem = event.getInventory().getHolder() instanceof GuiPanes;

        if (!isGuiItem) return;

        Player player = (Player) event.getWhoClicked();

        event.setCancelled(true);
        Inventory inventory = event.getClickedInventory();

        if (!(inventory.getHolder() instanceof GuiPanes)) {
            return;
        }

        GuiPanes guiPanes = (GuiPanes) inventory.getHolder();

        guiPanes.onclick(player, event.getClick(), event.getRawSlot());
    }
}
