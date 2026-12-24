package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.config.ConfiguredMenus;
import com.itsmavey.guitoolkit.config.Extensions;
import org.bukkit.plugin.Plugin;

import java.io.File;

final class ConfigTopic {

    private static final String RESOURCE = "menus/sample.yml";

    private ConfigTopic() {
    }

    static Menu menu(Plugin plugin, Menus menus) {
        if (!new File(plugin.getDataFolder(), RESOURCE).exists()) {
            plugin.saveResource(RESOURCE, false);
        }
        ConfiguredMenus configured = ConfiguredMenus.load(menus, plugin.getDataFolder().toPath(), new Extensions());
        return configured.menu("sample");
    }
}
