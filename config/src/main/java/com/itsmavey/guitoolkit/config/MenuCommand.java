package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Opens one configured menu, with what the player typed as its arguments.
 */
public final class MenuCommand implements TabExecutor {

    private final ConfiguredMenus configured;
    private final String menu;

    public MenuCommand(ConfiguredMenus configured, String menu) {
        this.configured = Objects.requireNonNull(configured, "configured");
        this.menu = Objects.requireNonNull(menu, "menu");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] typed) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can open menus.");
            return true;
        }
        Menu opened;
        try {
            opened = configured.menu(menu, typed);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(e.getMessage());
            return true;
        }
        configured.menus().open((Player) sender, opened);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] typed) {
        int last = typed.length - 1;
        return configured.suggestions(menu, last).stream()
                .filter(suggestion -> suggestion.regionMatches(true, 0, typed[last], 0, typed[last].length()))
                .collect(Collectors.toList());
    }
}
