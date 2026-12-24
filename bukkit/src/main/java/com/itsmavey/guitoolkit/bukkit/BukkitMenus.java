package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.platform.Platform;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.WindowFactory;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * Connects the menu engine to a plugin on a Bukkit server.
 */
public final class BukkitMenus {

    private BukkitMenus() {
    }

    public static Menus install(Plugin plugin, ServerVersion version) {
        BukkitScheduler scheduler = new BukkitScheduler(plugin);
        BukkitItems items = new BukkitItems(version.itemTags());
        Platform platform = new Platform(scheduler, items, version.skins(), version.books(), plugin.getLogger());
        Menus menus = new Menus(platform);
        registerWindows(menus, version, items);
        ChatPrompts chatPrompts = registerPrompts(menus, version, scheduler);
        menus.language(Translations.english(), player -> player.spigot().getLocale());
        Bukkit.getPluginManager().registerEvents(chatPrompts, plugin);
        Bukkit.getPluginManager().registerEvents(new MenuListener(menus.events(), plugin, menus::shutdown), plugin);
        return menus;
    }

    private static void registerWindows(Menus menus, ServerVersion version, BukkitItems items) {
        OpenWindows openWindows = version.openWindows();
        WindowFactory factory = (viewer, spec, input) -> new BukkitWindow(viewer, spec, openWindows);
        for (WindowType type : BukkitWindow.types()) {
            menus.register(type, factory);
        }
        version.windows(items).forEach(menus::register);
    }

    private static ChatPrompts registerPrompts(Menus menus, ServerVersion version, BukkitScheduler scheduler) {
        ChatPrompts chatPrompts = new ChatPrompts(scheduler);
        menus.register(Prompt.Kind.CHAT, chatPrompts);
        version.prompts(scheduler).forEach(menus::register);
        return chatPrompts;
    }
}
