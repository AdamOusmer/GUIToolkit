package com.itsmavey.guidemo;

import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.spigot.GuiToolkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class GuiToolkitPlugin extends JavaPlugin {

    private Menus menus;

    @Override
    public void onEnable() {
        menus = GuiToolkit.install(this);
    }

    @Override
    public void onDisable() {
        if (menus != null) {
            menus.shutdown();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            menus.open((Player) sender, DemoMenu.MAIN);
        } else {
            sender.sendMessage("Only players can open menus.");
        }
        return true;
    }
}
