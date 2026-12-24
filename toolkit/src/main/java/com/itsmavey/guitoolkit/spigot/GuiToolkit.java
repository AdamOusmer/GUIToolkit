package com.itsmavey.guitoolkit.spigot;

import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.bukkit.BukkitMenus;
import com.itsmavey.guitoolkit.v1_8_R3.Spigot1_8_R3;
import org.bukkit.plugin.Plugin;

/**
 * Wires the toolkit for a Spigot 1.8.8 server. Call {@link #install(Plugin)} once, from the main thread, in
 * {@code onEnable}.
 */
public final class GuiToolkit {

    private static final String SUPPORTED_VERSION = "v1_8_R3";

    private GuiToolkit() {
    }

    public static Menus install(Plugin plugin) {
        String found = serverVersion(plugin);
        if (!SUPPORTED_VERSION.equals(found)) {
            throw new IllegalStateException("GUIToolkit supports " + SUPPORTED_VERSION + " servers, found " + found);
        }
        return BukkitMenus.install(plugin, new Spigot1_8_R3());
    }

    private static String serverVersion(Plugin plugin) {
        String packageName = plugin.getServer().getClass().getPackage().getName();
        return packageName.substring(packageName.lastIndexOf('.') + 1);
    }
}
