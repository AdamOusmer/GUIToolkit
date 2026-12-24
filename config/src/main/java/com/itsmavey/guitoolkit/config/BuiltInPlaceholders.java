package com.itsmavey.guitoolkit.config;

import org.bukkit.entity.Player;

import java.math.BigDecimal;

final class BuiltInPlaceholders {

    private BuiltInPlaceholders() {
    }

    static void register(Registry<PlaceholderType> placeholders) {
        placeholders.register("player", argument -> context -> context.player().getName());
        placeholders.register("text", key -> {
            requireArgument(key, "{text: some.key}");
            return context -> context.menus().text(context.player(), key);
        });
        placeholders.register("argument", name -> {
            requireArgument(name, "{argument: name}");
            return context -> textOf(context.argument(name));
        });
    }

    private static void requireArgument(String argument, String example) {
        if (argument == null) {
            throw new IllegalArgumentException("this placeholder is written like " + example);
        }
    }

    private static String textOf(Object value) {
        if (value instanceof Player) {
            return ((Player) value).getName();
        }
        return value instanceof Double ? BigDecimal.valueOf((Double) value).stripTrailingZeros().toPlainString() : value.toString();
    }
}
