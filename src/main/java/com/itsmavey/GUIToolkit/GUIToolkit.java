package com.itsmavey.GUIToolkit;

import com.itsmavey.GUIToolkit.Listeners.GlobalListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class GUIToolkit extends JavaPlugin {

    @Override
    public void onEnable() {

        getServer().getPluginManager().registerEvents(new GlobalListener(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
