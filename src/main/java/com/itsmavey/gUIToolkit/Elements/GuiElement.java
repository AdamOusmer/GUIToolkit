package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;

public interface GuiElement {
    Icon getIcon();
    void onClick();
}
