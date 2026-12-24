package com.itsmavey.guitoolkit.config;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.function.Consumer;

final class LeatherColorFormat extends MetaFormat<LeatherArmorMeta> {

    LeatherColorFormat() {
        super("leather-color", LeatherArmorMeta.class);
    }

    @Override
    Consumer<LeatherArmorMeta> read(Settings settings, String key) {
        Color color = color(settings, key, settings.string(key));
        return meta -> meta.setColor(color);
    }

    @Override
    Object write(LeatherArmorMeta meta) {
        return meta.getColor().equals(Bukkit.getItemFactory().getDefaultLeatherColor()) ? null : hex(meta.getColor());
    }
}
