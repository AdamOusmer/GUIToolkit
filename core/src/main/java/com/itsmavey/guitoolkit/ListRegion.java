package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.AsyncState;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * A row of cells showing part of a list, starting at an offset that moves in steps.
 */
abstract class ListRegion<T> {

    private final Pane pane;
    private final int capacity;
    private final int stepSize;
    private final State<List<T>> source;
    private final Snapshot<List<T>> items;
    private final Function<? super T, Item> render;
    private final BiConsumer<Player, T> onClick;
    private final MutableState<Integer> position = State.of(0);
    private Item loading;

    ListRegion(Pane pane, int[] cells, int stepSize, State<List<T>> items,
               Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        if (cells.length == 0) {
            throw new IllegalArgumentException("A list needs at least one free cell");
        }
        this.pane = pane;
        this.capacity = cells.length;
        this.stepSize = stepSize;
        this.source = Objects.requireNonNull(items, "items");
        this.items = pane.view().attach(new Snapshot<>(pane.view(), items));
        this.render = Objects.requireNonNull(render, "render");
        this.onClick = Objects.requireNonNull(onClick, "onClick");
        for (int index = 0; index < cells.length; index++) {
            pane.place(cells[index], new Entry(index));
        }
    }

    public final boolean hasNext() {
        return position() < lastPosition();
    }

    public final boolean hasPrevious() {
        return position() > 0;
    }

    final int position() {
        return Math.min(position.get(), lastPosition());
    }

    final int lastPosition() {
        int hidden = items.get().size() - capacity;
        return hidden <= 0 ? 0 : (hidden + stepSize - 1) / stepSize;
    }

    final void moveTo(int wanted) {
        position.set(Math.max(0, Math.min(lastPosition(), wanted)));
    }

    final void showWhileLoading(Item item) {
        loading = Objects.requireNonNull(item, "item");
    }

    final Button control(int x, int y, Item item, Item disabled, int distance) {
        Objects.requireNonNull(item, "item");
        return control(x, y, target -> item, disabled, distance);
    }

    /**
     * The item is drawn from the position the button leads to, starting at 1.
     */
    final Button control(int x, int y, IntFunction<Item> item, Item disabled, int distance) {
        Objects.requireNonNull(item, "item");
        BooleanSupplier possible = distance > 0 ? this::hasNext : this::hasPrevious;
        return pane.button(x, y, () -> possible.getAsBoolean() ? item.apply(position() + distance + 1) : disabled,
                player -> moveTo(position() + distance));
    }

    final Button indicator(int x, int y, BiFunction<Integer, Integer, Item> render) {
        Objects.requireNonNull(render, "render");
        return pane.item(x, y, () -> render.apply(position() + 1, lastPosition() + 1));
    }

    final Pane pane() {
        return pane;
    }

    private T at(int index) {
        List<T> all = items.get();
        int place = position() * stepSize + index;
        return place < all.size() ? all.get(place) : null;
    }

    private boolean isLoading() {
        return source instanceof AsyncState && ((AsyncState<List<T>>) source).isLoading();
    }

    private final class Entry extends Element {

        private final int index;
        private T shown;

        private Entry(int index) {
            this.index = index;
        }

        @Override
        protected Item render() {
            boolean waiting = loading != null && isLoading();
            shown = waiting ? null : at(index);
            return waiting ? loading : shown == null ? null : render.apply(shown);
        }

        @Override
        protected void click(Player player, Click click) {
            if (shown != null) {
                onClick.accept(player, shown);
            }
        }
    }
}
