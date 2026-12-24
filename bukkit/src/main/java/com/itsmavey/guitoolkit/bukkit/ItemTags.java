package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * Reads and writes item data that Bukkit's item meta does not cover. Every writing method returns the changed stack, which
 * may be a new one.
 */
public interface ItemTags {

    /**
     * False for blocks a player can never hold, such as REDSTONE_TORCH_OFF. Clients show an empty slot for them.
     */
    boolean isItem(Material material);

    /**
     * Adds raw NBT written in Mojangson. Data the stack already has wins.
     */
    ItemStack merge(ItemStack stack, String mojangson);

    ItemStack write(ItemStack stack, Map<String, Object> tags);

    Optional<Object> read(ItemStack stack, String key);

    ItemStack glow(ItemStack stack);

    ItemStack texture(ItemStack head, String base64);

    Optional<String> texture(ItemStack head);
}
