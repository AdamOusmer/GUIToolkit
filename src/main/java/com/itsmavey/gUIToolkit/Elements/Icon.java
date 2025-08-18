package com.itsmavey.gUIToolkit.Elements;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import com.itsmavey.gUIToolkit.utils.SkullUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Icon {

    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();
    private ItemStack itemStack;

    public static ItemStack getHead(String base64) {
        return SkullUtils.itemWithBase64(SkullUtils.createSkull(), base64);
    }

    public Icon(String title, List<String> lore, ItemStack itemStack, int amount) {
        this.itemStack = Objects.requireNonNull(itemStack);

        this.itemStack.setAmount(amount);

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setDisplayName(title);
            itemMeta.setLore(lore);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public Icon(String title, List<String> lore, ItemStack itemStack) {
        this(title, lore, itemStack, 1);
    }

    public Icon(Component title, List<String> lore, ItemStack itemStack, int amount) {
        this.itemStack = Objects.requireNonNull(itemStack);

        this.itemStack.setAmount(amount);

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setDisplayName(LEGACY_SERIALIZER.serialize(title));
            itemMeta.setLore(lore);
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public Icon(Component title, List<String> lore, ItemStack itemStack) {
        this(title, lore, itemStack, 1);
    }

    public String getTitle() {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        return itemMeta != null ? itemMeta.getDisplayName() : "";
    }

    public List<String> getLore() {
        ItemMeta itemMeta = this.itemStack.getItemMeta();
        return itemMeta != null ? itemMeta.getLore() : Arrays.asList(); // Replaced List.of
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

    public int setAmount(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Amount must be at least 1");
        }
        this.itemStack.setAmount(amount);
        return this.itemStack.getAmount();
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = Objects.requireNonNull(itemStack);
    }

}