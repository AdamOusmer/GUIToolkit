package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.Menus;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;

/**
 * Who an action, requirement or placeholder is for, and what the menu was opened with.
 */
public final class MenuContext {

    private final ConfiguredMenus configured;
    private final Player player;
    private final MenuView view;
    private final Map<String, Object> arguments;
    private boolean stopped;

    MenuContext(ConfiguredMenus configured, Player player, MenuView view, Map<String, Object> arguments) {
        this.configured = configured;
        this.player = player;
        this.view = view;
        this.arguments = arguments;
    }

    public Player player() {
        return player;
    }

    /**
     * Empty before the menu opens and after it closed.
     */
    public Optional<MenuView> view() {
        return Optional.ofNullable(view);
    }

    public Menus menus() {
        return configured.menus();
    }

    public Object argument(String name) {
        Object argument = arguments.get(name);
        if (argument == null) {
            throw new IllegalArgumentException("This menu has no argument named " + name);
        }
        return argument;
    }

    /**
     * Opens another configured menu. Going back from it leads here.
     */
    public void open(String menu, String... arguments) {
        Menu next = configured.menu(menu, arguments);
        if (view == null) {
            menus().open(player, next);
        } else {
            view.open(next);
        }
    }

    /**
     * Skips the rest of the running action list.
     */
    public void stop() {
        stopped = true;
    }

    boolean isStopped() {
        return stopped;
    }

    void after(int ticks, Runnable action) {
        if (view == null) {
            menus().scheduler().later(ticks, action);
        } else {
            view.after(ticks, action);
        }
    }
}
