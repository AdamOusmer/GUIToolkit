package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.text.Legacy;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The definition of a menu. It holds no per-player data, so one definition can be kept in a constant and opened for
 * everyone; the layout runs once for each opening. Data shared by several players belongs in a state or storage created
 * outside the layout.
 */
public final class Menu {

    private final WindowType window;
    private final int rows;
    private final String title;
    private final Consumer<? super MenuView> layout;
    private final Predicate<Player> access;
    private final Menu parent;
    private final boolean coversPlayerInventory;

    private Menu(WindowType window, int rows, String title, Consumer<? super MenuView> layout,
                 Predicate<Player> access, Menu parent, boolean coversPlayerInventory) {
        this.window = window;
        this.rows = rows;
        this.title = title;
        this.layout = layout;
        this.access = access;
        this.parent = parent;
        this.coversPlayerInventory = coversPlayerInventory;
    }

    public static Menu of(WindowType window, int rows, String title, Consumer<? super MenuView> layout) {
        Objects.requireNonNull(window, "window").slots(rows);
        return new Menu(window, rows, Legacy.colored(title), Objects.requireNonNull(layout, "layout"), player -> true, null, false);
    }

    public static Menu of(WindowType window, String title, Consumer<? super MenuView> layout) {
        return of(window, window.maxRows(), title, layout);
    }

    public static Menu chest(int rows, String title, Consumer<? super MenuView> layout) {
        return of(WindowType.CHEST, rows, title, layout);
    }

    public static Menu chest(int rows, Component title, Consumer<? super MenuView> layout) {
        return chest(rows, Legacy.from(title), layout);
    }

    public static Menu hopper(String title, Consumer<? super MenuView> layout) {
        return of(WindowType.HOPPER, title, layout);
    }

    public static Menu hopper(Component title, Consumer<? super MenuView> layout) {
        return hopper(Legacy.from(title), layout);
    }

    public static Menu dispenser(String title, Consumer<? super MenuView> layout) {
        return of(WindowType.DISPENSER, title, layout);
    }

    public static Menu dispenser(Component title, Consumer<? super MenuView> layout) {
        return dispenser(Legacy.from(title), layout);
    }

    /**
     * Lets only some players open this menu. For everyone else, opening it does nothing.
     */
    public Menu onlyFor(Predicate<Player> access) {
        return new Menu(window, rows, title, layout, Objects.requireNonNull(access, "access"), parent, coversPlayerInventory);
    }

    /**
     * Sets where {@link MenuView#back()} leads when the player did not come from another menu.
     */
    public Menu parent(Menu parent) {
        return new Menu(window, rows, title, layout, access, Objects.requireNonNull(parent, "parent"), coversPlayerInventory);
    }

    /**
     * Also draws over the player's own inventory, which stays untouched and comes back when the menu closes. A window of
     * nine columns gets four more rows; every window can use {@link MenuView#playerInventory()}.
     */
    public Menu coverPlayerInventory() {
        return new Menu(window, rows, title, layout, access, parent, true);
    }

    public WindowType window() {
        return window;
    }

    public int rows() {
        return rows;
    }

    public String title() {
        return title;
    }

    boolean coversPlayerInventory() {
        return coversPlayerInventory;
    }

    boolean allows(Player player) {
        return access.test(player);
    }

    Menu parent() {
        return parent;
    }

    void layOut(MenuView view) {
        layout.accept(view);
    }

    @Override
    public String toString() {
        return "\"" + title + "\"";
    }
}
