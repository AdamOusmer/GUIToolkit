package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * A list that moves one row at a time. Rows count from 0, and scrolling past either end does nothing.
 */
public final class Scroll<T> extends ListRegion<T> {

    Scroll(Pane pane, int[] cells, State<List<T>> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        super(pane, cells, cellsPerRow(pane, cells), items, render, onClick);
    }

    public int line() {
        return position();
    }

    public int lastLine() {
        return lastPosition();
    }

    public Scroll<T> line(int line) {
        moveTo(line);
        return this;
    }

    public Scroll<T> down() {
        return line(line() + 1);
    }

    public Scroll<T> up() {
        return line(line() - 1);
    }

    /**
     * Shows this item in every cell while an asynchronous list is still loading.
     */
    public Scroll<T> loading(Item item) {
        showWhileLoading(item);
        return this;
    }

    public Button down(int x, int y, Item item) {
        return down(x, y, item, null);
    }

    public Button down(int x, int y, Item item, Item disabled) {
        return control(x, y, item, disabled, 1);
    }

    public Button up(int x, int y, Item item) {
        return up(x, y, item, null);
    }

    public Button up(int x, int y, Item item, Item disabled) {
        return control(x, y, item, disabled, -1);
    }

    private static int cellsPerRow(Pane pane, int[] cells) {
        int[] rows = Arrays.stream(cells).map(cell -> cell / pane.width()).distinct().toArray();
        if (rows.length == 0 || cells.length % rows.length != 0) {
            throw new IllegalArgumentException("Every row of a scrolling list needs the same number of cells");
        }
        return cells.length / rows.length;
    }
}
