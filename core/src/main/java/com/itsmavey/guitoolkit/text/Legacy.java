package com.itsmavey.guitoolkit.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

import java.util.Objects;

/**
 * Converts text to the section-sign format 1.8 clients understand.
 */
public final class Legacy {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacySection();
    private static final String COLOR_CODES = "0123456789abcdefr";

    private Legacy() {
    }

    public static String colored(String text) {
        return ChatColor.translateAlternateColorCodes('&', Objects.requireNonNull(text, "text"));
    }

    public static String from(Component text) {
        return SERIALIZER.serialize(Objects.requireNonNull(text, "text"));
    }

    public static String fromItemText(Component text) {
        return from(Objects.requireNonNull(text, "text").decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
    }

    public static String withDefaultColor(String text, ChatColor color) {
        boolean colored = text.length() >= 2 && text.charAt(0) == ChatColor.COLOR_CHAR
                && COLOR_CODES.indexOf(Character.toLowerCase(text.charAt(1))) >= 0;
        return colored || text.isEmpty() ? text : color + text;
    }
}
