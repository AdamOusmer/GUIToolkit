package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * A list split into pages. Pages count from 0, and asking for a page that does not exist shows the nearest one.
 */
public final class Pages<T> extends ListRegion<T> {

    Pages(Pane pane, int[] cells, State<List<T>> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        super(pane, cells, cells.length, items, render, onClick);
    }

    public int page() {
        return position();
    }

    public int count() {
        return lastPosition() + 1;
    }

    public Pages<T> page(int page) {
        moveTo(page);
        return this;
    }

    public Pages<T> next() {
        return page(page() + 1);
    }

    public Pages<T> previous() {
        return page(page() - 1);
    }

    /**
     * Shows this item in every cell while an asynchronous list is still loading.
     */
    public Pages<T> loading(Item item) {
        showWhileLoading(item);
        return this;
    }

    /**
     * Adds a next-page button that disappears on the last page.
     */
    public Button next(int x, int y, Item item) {
        return next(x, y, item, null);
    }

    public Button next(int x, int y, Item item, Item disabled) {
        return control(x, y, item, disabled, 1);
    }

    /**
     * Draws the button from the page it leads to, starting at 1. The disabled item may be null.
     */
    public Button next(int x, int y, IntFunction<Item> item, Item disabled) {
        return control(x, y, item, disabled, 1);
    }

    /**
     * Adds a previous-page button that disappears on the first page.
     */
    public Button previous(int x, int y, Item item) {
        return previous(x, y, item, null);
    }

    public Button previous(int x, int y, Item item, Item disabled) {
        return control(x, y, item, disabled, -1);
    }

    public Button previous(int x, int y, IntFunction<Item> item, Item disabled) {
        return control(x, y, item, disabled, -1);
    }

    /**
     * Adds an item drawn from the current page, starting at 1, and the number of pages.
     */
    public Button pageItem(int x, int y, BiFunction<Integer, Integer, Item> render) {
        return indicator(x, y, render);
    }

    /**
     * Adds the usual previous button, page number and next button to a row. Cells already in use are left alone, so
     * place your own version of any of them first.
     */
    public Pages<T> toolbar(int y) {
        return toolbar(y, (role, page, pages) -> null);
    }

    /**
     * Adds the same row with items of your own.
     */
    public Pages<T> toolbar(int y, Toolbar toolbar) {
        Objects.requireNonNull(toolbar, "toolbar");
        int last = pane().width() - 1;
        if (pane().isFree(pane().cell(0, y))) {
            previous(0, y, page -> tool(toolbar, Toolbar.Role.PREVIOUS, page), null);
        }
        if (last > 1 && pane().isFree(pane().cell(last / 2, y))) {
            pageItem(last / 2, y, (page, count) -> tool(toolbar, Toolbar.Role.PAGE, page));
        }
        if (last > 0 && pane().isFree(pane().cell(last, y))) {
            next(last, y, page -> tool(toolbar, Toolbar.Role.NEXT, page), null);
        }
        return this;
    }

    private Item tool(Toolbar toolbar, Toolbar.Role role, int page) {
        Item item = toolbar.item(role, page, count());
        return item == null ? usualTool(role, page) : item;
    }

    private Item usualTool(Toolbar.Role role, int page) {
        MenuView view = pane().view();
        switch (role) {
            case PREVIOUS:
                return Item.of(Material.ARROW, view.text(Translations.PREVIOUS_PAGE));
            case NEXT:
                return Item.of(Material.ARROW, view.text(Translations.NEXT_PAGE));
            default:
                return Item.of(Material.PAPER, view.text(Translations.PAGE, page, count()));
        }
    }
}
