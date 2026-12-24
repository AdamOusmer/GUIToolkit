package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.function.Consumer;

/**
 * One key for data that only some materials have.
 */
abstract class MetaFormat<M extends ItemMeta> {

    private final String key;
    private final Class<M> type;

    MetaFormat(String key, Class<M> type) {
        this.key = key;
        this.type = type;
    }

    /**
     * Reads everything now and returns what to do with each new item.
     */
    abstract Consumer<M> read(Settings settings, String key);

    /**
     * Returns null when there is nothing to write.
     */
    abstract Object write(M meta);

    final Item read(Item item, Settings settings) {
        if (!settings.has(key)) {
            return item;
        }
        if (!type.isInstance(Bukkit.getItemFactory().getItemMeta(item.material()))) {
            throw settings.problem(key, item.material() + " cannot have this");
        }
        return item.meta(type, read(settings, key));
    }

    final void write(ItemMeta meta, Map<String, Object> values) {
        Object written = type.isInstance(meta) ? write(type.cast(meta)) : null;
        if (written != null) {
            values.put(key, written);
        }
    }

    static Color color(Settings settings, String key, String text) {
        try {
            return Color.fromRGB(Integer.parseInt(text.replaceFirst("^#", ""), 16));
        } catch (IllegalArgumentException e) {
            throw settings.problem(key, "expected a colour like #ff8800, got " + text);
        }
    }

    static String hex(Color color) {
        return String.format("#%06x", color.asRGB());
    }
}
