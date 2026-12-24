package com.itsmavey.guitoolkit.spigot.server;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * A chest menu written directly against Bukkit, as the least work a plugin can do.
 */
final class HandMadeMenu implements Listener {

    private final Inventory inventory;
    private final Map<Integer, Runnable> buttons = new HashMap<>();

    HandMadeMenu(int rows, String title) {
        this.inventory = Bukkit.createInventory(null, rows * 9, title);
    }

    HandMadeMenu listen(Plugin plugin) {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        return this;
    }

    void open(Player player) {
        player.openInventory(inventory);
    }

    void set(int slot, ItemStack stack) {
        inventory.setItem(slot, stack);
    }

    void button(int slot, Runnable action) {
        buttons.put(slot, action);
    }

    /**
     * Empties and fills the whole window and sends all of it.
     */
    void redraw(Consumer<HandMadeMenu> content) {
        inventory.clear();
        content.accept(this);
        for (HumanEntity viewer : new ArrayList<>(inventory.getViewers())) {
            ((Player) viewer).updateInventory();
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!inventory.equals(event.getInventory())) {
            return;
        }
        event.setCancelled(true);
        Runnable action = buttons.get(event.getRawSlot());
        if (action != null) {
            action.run();
        }
    }

    static ItemStack stack(Material material, int amount, String name, String... lore) {
        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        meta.setLore(Arrays.stream(lore).map(line -> ChatColor.translateAlternateColorCodes('&', line)).collect(Collectors.toList()));
        stack.setItemMeta(meta);
        return stack;
    }
}
