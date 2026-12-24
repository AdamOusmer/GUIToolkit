package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Objects;
import java.util.Optional;

final class BukkitItems implements ItemRenderer {

    private final ItemTags tags;

    BukkitItems(ItemTags tags) {
        this.tags = Objects.requireNonNull(tags, "tags");
    }

    @Override
    public ItemStack render(Item item) {
        ItemStack stack = item.base();
        if (stack.getType() == Material.AIR) {
            return stack;
        }
        if (!tags.isItem(stack.getType())) {
            throw new IllegalArgumentException(stack.getType() + " exists only as a block, so no slot can show it");
        }
        ItemMeta meta = stack.getItemMeta();
        item.name().ifPresent(meta::setDisplayName);
        if (item.hasLore()) {
            meta.setLore(item.lore());
        }
        item.enchantments().forEach((enchantment, level) -> meta.addEnchant(enchantment, level, true));
        if (!item.flags().isEmpty()) {
            meta.addItemFlags(item.flags().toArray(new ItemFlag[0]));
        }
        if (hasBareGlow(item)) {
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        if (item.unbreakable()) {
            meta.spigot().setUnbreakable(true);
        }
        applySkullOwner(item, meta);
        item.editMeta(meta);
        stack.setItemMeta(meta);
        return applyTags(item, stack);
    }

    @Override
    public Optional<Object> tag(ItemStack stack, String key) {
        return tags.read(stack, key);
    }

    @Override
    public Optional<String> texture(ItemStack head) {
        return tags.texture(head);
    }

    private static void applySkullOwner(Item item, ItemMeta meta) {
        if (!(meta instanceof SkullMeta)) {
            return;
        }
        item.skull().flatMap(Skull::owner).filter(owner -> !Skull.isPlayerId(owner)).ifPresent(((SkullMeta) meta)::setOwner);
    }

    private ItemStack applyTags(Item item, ItemStack stack) {
        ItemStack result = stack;
        if (item.nbt().isPresent()) {
            result = tags.merge(result, item.nbt().get());
        }
        if (!item.tags().isEmpty()) {
            result = tags.write(result, item.tags());
        }
        Optional<String> texture = item.skull().flatMap(Skull::texture);
        if (texture.isPresent()) {
            result = tags.texture(result, texture.get());
        }
        if (hasBareGlow(item)) {
            result = tags.glow(result);
        }
        return result;
    }

    private static boolean hasBareGlow(Item item) {
        return item.glowing() && item.enchantments().isEmpty();
    }
}
