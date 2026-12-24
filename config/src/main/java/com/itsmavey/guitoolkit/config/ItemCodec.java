package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.text.Legacy;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Saves items with the keys menu files use, plus {@code literal: true} when an ampersand must stay as it is; menu files
 * know that key only for the texts of a {@code book}. Data that Bukkit's item meta does not know is lost, such as a glow
 * without enchantments.
 */
public final class ItemCodec {

    private final Menus menus;

    public ItemCodec(Menus menus) {
        this.menus = Objects.requireNonNull(menus, "menus");
    }

    public Item read(ConfigurationSection section) {
        Settings settings = new Settings(new Loading(new Extensions()), "item", section.getCurrentPath(), ConfigFiles.plain(section));
        Item item = ItemFormat.read(settings);
        UnaryOperator<String> style = ItemFormat.textStyle(settings);
        if (settings.has("name")) {
            String name = style.apply(settings.string("name"));
            item = item.meta(ItemMeta.class, meta -> meta.setDisplayName(name));
        }
        if (settings.has("lore")) {
            List<String> lore = settings.strings("lore").stream().map(style).collect(Collectors.toList());
            item = item.meta(ItemMeta.class, meta -> meta.setLore(lore));
        }
        if (settings.has("skull")) {
            Item plain = item;
            Skull skull = Skull.parse(settings.string("skull"))
                    .orElseThrow(() -> settings.problem("skull", "not a player or a head texture"));
            item = settings.checked("skull", () -> plain.skull(skull));
        }
        settings.rejectUnreadKeys();
        return item;
    }

    /**
     * Replaces everything in the section.
     */
    public void write(ItemStack stack, ConfigurationSection section) {
        Map<String, Object> values = new LinkedHashMap<>();
        ItemFormat.write(stack, values);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            values.put("name", meta.getDisplayName());
        }
        if (meta != null && meta.hasLore()) {
            values.put("lore", meta.getLore());
        }
        if (stack.getType() == Material.SKULL_ITEM) {
            skull(stack, (SkullMeta) meta).ifPresent(skull -> values.put("skull", skull));
        }
        String texts = values.toString();
        if (!Legacy.colored(texts).equals(texts)) {
            values.put("literal", true);
        }
        section.getKeys(false).forEach(key -> section.set(key, null));
        values.forEach((key, value) -> {
            if (value instanceof Map) {
                section.createSection(key, (Map<?, ?>) value);
            } else {
                section.set(key, value);
            }
        });
    }

    private Optional<String> skull(ItemStack stack, SkullMeta meta) {
        Optional<String> texture = menus.texture(stack);
        return texture.isPresent() ? texture : Optional.ofNullable(meta.getOwner());
    }
}
