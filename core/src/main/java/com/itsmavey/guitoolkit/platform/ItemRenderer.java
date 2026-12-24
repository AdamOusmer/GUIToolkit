package com.itsmavey.guitoolkit.platform;

import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public interface ItemRenderer {

    /**
     * Builds a new stack without waiting for a skin. A skull known by name keeps that name as its owner; one known only by
     * id becomes a plain player head.
     */
    ItemStack render(Item item);

    /**
     * Reads back a value stored with {@link Item#tag}.
     */
    Optional<Object> tag(ItemStack stack, String key);

    /**
     * Reads the base64 texture of a player head.
     */
    Optional<String> texture(ItemStack head);
}
