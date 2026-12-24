package com.itsmavey.guitoolkit.platform;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface WindowFactory {

    Window create(Player viewer, WindowSpec spec, WindowInput input);
}
