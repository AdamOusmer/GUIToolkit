package com.itsmavey.guitoolkit.platform;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * Shows a book to read, without giving it to the player.
 */
@FunctionalInterface
public interface BookViewer {

    void show(Player viewer, List<String> pages);
}
