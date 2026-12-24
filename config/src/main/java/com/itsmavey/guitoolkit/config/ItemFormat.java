package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.text.Legacy;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

final class ItemFormat {

    private static final int MAX_LEVEL = Short.MAX_VALUE;
    private static final List<MetaFormat<?>> META_FORMATS = Arrays.asList(new LeatherColorFormat(), new StoredEnchantmentsFormat(),
            new BannerFormat(), new BookFormat(), new FireworkFormat(), new FireworkChargeFormat(), new PotionFormat());

    private ItemFormat() {
    }

    static Item read(Settings settings) {
        Item item = settings.has("item") ? settings.entry("item").create(Extensions::items, ItemType::create) : material(settings);
        if (settings.has("amount")) {
            item = withAmount(item, settings);
        }
        if (settings.has("enchantments")) {
            for (Map.Entry<Enchantment, Integer> enchantment : enchantments(settings, "enchantments").entrySet()) {
                item = item.enchant(enchantment.getKey(), enchantment.getValue());
            }
        }
        if (settings.has("nbt")) {
            item = item.nbt(settings.string("nbt"));
        }
        item = item.flags(settings.strings("flags").stream()
                .map(flag -> settings.constant("flags", flag, ItemFlag.class)).toArray(ItemFlag[]::new));
        item = item.glow(settings.flag("glow")).unbreakable(settings.flag("unbreakable"));
        for (MetaFormat<?> format : META_FORMATS) {
            item = format.read(item, settings);
        }
        return item;
    }

    static void write(ItemStack stack, Map<String, Object> values) {
        values.put("material", stack.getDurability() == 0 ? stack.getType().name() : stack.getType() + ":" + stack.getDurability());
        if (stack.getAmount() != 1) {
            values.put("amount", stack.getAmount());
        }
        if (!stack.hasItemMeta()) {
            return;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta.hasEnchants()) {
            values.put("enchantments", names(meta.getEnchants()));
        }
        if (!meta.getItemFlags().isEmpty()) {
            values.put("flags", meta.getItemFlags().stream().map(ItemFlag::name).collect(Collectors.toList()));
        }
        if (meta.spigot().isUnbreakable()) {
            values.put("unbreakable", true);
        }
        META_FORMATS.forEach(format -> format.write(meta, values));
    }

    /**
     * Texts are coloured with {@code &}, unless the item says that they are literal.
     */
    static UnaryOperator<String> textStyle(Settings settings) {
        return settings.flag("literal") ? UnaryOperator.identity() : Legacy::colored;
    }

    static Map<Enchantment, Integer> enchantments(Settings settings, String key) {
        Settings levels = settings.section(key);
        return levels.keys().stream()
                .collect(Collectors.toMap(name -> enchantment(levels, name), name -> levels.integer(name, 1, 1, MAX_LEVEL)));
    }

    static Map<String, Integer> names(Map<Enchantment, Integer> enchantments) {
        return enchantments.entrySet().stream().collect(Collectors.toMap(entry -> entry.getKey().getName(), Map.Entry::getValue));
    }

    private static Item material(Settings settings) {
        String material = settings.string("material");
        return Item.parse(material).orElseThrow(() -> settings.problem("material", "unknown material " + material));
    }

    private static Item withAmount(Item item, Settings settings) {
        return settings.checked("amount", () -> item.amount(settings.integer("amount")));
    }

    private static Enchantment enchantment(Settings levels, String name) {
        Enchantment enchantment = Enchantment.getByName(name.toUpperCase(Locale.ROOT));
        if (enchantment == null) {
            throw levels.problem(name, "unknown enchantment");
        }
        return enchantment;
    }
}
