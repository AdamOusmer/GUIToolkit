package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.spigot.GuiToolkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ShowcasePlugin extends JavaPlugin {

    private Menus menus;
    private Menu hub;

    @Override
    public void onEnable() {
        menus = GuiToolkit.install(this);
        menus.install(new ClickSound(Sound.CLICK));
        hub = Hub.menu(this, menus);
    }

    @Override
    public void onDisable() {
        if (menus != null) {
            menus.shutdown();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can open the showcase.");
            return true;
        }
        menus.open((Player) sender, hub);
        return true;
    }
}
