package com.itsmavey.GUIToolkit.Elements;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import com.itsmavey.GUIToolkit.utils.SkullUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Icon {

    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();
    private ItemStack itemStack;

    public static ItemStack getHead(String base64) {
        return SkullUtils.itemWithBase64(SkullUtils.createSkull(), base64);
    }

    public Icon(String title, ItemStack itemStack, int amount, String... lore) {
        this(title, itemStack, amount, Arrays.asList(lore));
    }

    public Icon(String title, ItemStack itemStack, int amount, List<String> lore) {
        this.itemStack = Objects.requireNonNull(itemStack);

        this.itemStack.setAmount(amount);

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setDisplayName(title);
            itemMeta.setLore(lore);
            this.itemStack.setItemMeta(itemMeta);
        }
    }


    public Icon(String title, ItemStack itemStack, String... lore) {
        this(title, itemStack, 1, lore);
    }

    public Icon(String title, ItemStack itemStack, List<String> lore) {
        this(title, itemStack, 1, lore);
    }

    public Icon(Component title, ItemStack itemStack, int amount, String... lore) {
        this(title, itemStack, amount, Arrays.asList(lore));
    }

    public Icon(Component title, ItemStack itemStack, int amount, List<String> lore) {
        this.itemStack = Objects.requireNonNull(itemStack);

        this.itemStack.setAmount(amount);

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setDisplayName(LEGACY_SERIALIZER.serialize(title));
            itemMeta.setLore(lore);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public Icon(Component title, ItemStack itemStack, String... lore) {
        this(title, itemStack, 1, lore);
    }

    public String getTitle() {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        return itemMeta != null ? itemMeta.getDisplayName() : "";
    }

    public List<String> getLore() {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        return itemMeta != null ? itemMeta.getLore() : Collections.emptyList(); // Replaced List.of
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    public int getAmount() {
        return this.itemStack.getAmount();
    }

    public void setTitle(String title) {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(title);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public void setTitle(Component title) {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        String legacyTitle = LEGACY_SERIALIZER.serialize(title);
        if (itemMeta != null) {
            itemMeta.setDisplayName(legacyTitle);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public void setLore(List<String> lore) {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setLore(lore);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public void setLore(String... lore) {
        this.setLore(Arrays.asList(lore));
    }

    public void setAmount(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Amount must be at least 1");
        }
        this.itemStack.setAmount(amount);
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = Objects.requireNonNull(itemStack);
    }

}