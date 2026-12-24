package com.itsmavey.guitoolkit;

import org.bukkit.entity.Player;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A menu written as a class. Override the steps it needs and open {@link #menu()}. One instance serves every player, so
 * keep nothing about a single player in its fields.
 */
public abstract class MenuTemplate {

    private final Menu menu;

    /**
     * Takes the window to use, for example {@code layout -> Menu.chest(3, "Shop", layout)}.
     */
    protected MenuTemplate(Function<Consumer<MenuView>, Menu> window) {
        Menu described = window.apply(this::layOut);
        this.menu = described.onlyFor(player -> described.allows(player) && mayOpen(player));
    }

    public final Menu menu() {
        return menu;
    }

    /**
     * Returns false to keep the menu from opening.
     */
    protected boolean mayOpen(Player player) {
        return true;
    }

    /**
     * Places the items, once for each opening. It is too late to call {@link MenuView#cancel()}.
     */
    protected abstract void render(MenuView view);

    /**
     * Runs before every {@link MenuView#refresh()}.
     */
    protected void update(MenuView view) {
    }

    /**
     * Sees every click on a slot before the slot itself does.
     */
    protected void clicked(Click click) {
    }

    /**
     * Runs once, when the player has left this menu for good.
     */
    protected void closed(Player player) {
    }

    /**
     * Connects the steps above to a view. An extension of this class may connect more.
     */
    protected void layOut(MenuView view) {
        view.confirm();
        view.onRefresh(() -> update(view));
        view.onClick((player, click) -> clicked(click));
        view.onClose(this::closed);
        render(view);
    }
}
