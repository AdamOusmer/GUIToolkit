package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.MenuEvents;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

final class MenuListener implements Listener {

    private final MenuEvents events;
    private final Plugin plugin;
    private final Runnable onPluginDisabled;

    MenuListener(MenuEvents events, Plugin plugin, Runnable onPluginDisabled) {
        this.events = Objects.requireNonNull(events, "events");
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.onPluginDisabled = Objects.requireNonNull(onPluginDisabled, "onPluginDisabled");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player) || event.isCancelled()) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        event.setCancelled(true);
        boolean cancel = events.click(player, event.getRawSlot(), event.getClick(), event.getAction(), event.getHotbarButton());
        if (!cancel) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player) || event.isCancelled()) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        event.setCancelled(true);
        boolean cancel = events.drag(player, event.getRawSlots(), event.getType());
        if (!cancel) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            events.closed((Player) event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void onOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof Player) {
            events.interrupted((Player) event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void onTeleport(PlayerTeleportEvent event) {
        events.interrupted(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    void onDeath(PlayerDeathEvent event) {
        events.died(event.getEntity());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    void onQuit(PlayerQuitEvent event) {
        events.quit(event.getPlayer());
    }

    @EventHandler
    void onPluginDisable(PluginDisableEvent event) {
        if (event.getPlugin() == plugin) {
            onPluginDisabled.run();
        }
    }
}
