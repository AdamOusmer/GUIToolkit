package com.itsmavey.guitoolkit.config;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.Map;
import java.util.function.Consumer;

final class StoredEnchantmentsFormat extends MetaFormat<EnchantmentStorageMeta> {

    StoredEnchantmentsFormat() {
        super("stored-enchantments", EnchantmentStorageMeta.class);
    }

    @Override
    Consumer<EnchantmentStorageMeta> read(Settings settings, String key) {
        Map<Enchantment, Integer> enchantments = ItemFormat.enchantments(settings, key);
        return meta -> enchantments.forEach((enchantment, level) -> meta.addStoredEnchant(enchantment, level, true));
    }

    @Override
    Object write(EnchantmentStorageMeta meta) {
        return meta.hasStoredEnchants() ? ItemFormat.names(meta.getStoredEnchants()) : null;
    }
}
