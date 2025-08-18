package com.itsmavey.gUIToolkit;

import com.itsmavey.gUIToolkit.Listeners.GlobalListener;
import com.itsmavey.gUIToolkit.Pane.Pane;
import com.itsmavey.gUIToolkit.Pane.Types;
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
