package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;


public interface GuiElement {
    Icon getIcon();
    void onClick(Player player, ClickType clickType);
    int[] getPosition();
}
