package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Steps through a list of options: a left click moves forward, a right click backward.
 */
public final class Cycle<T> extends Element {

    private final List<T> options;
    private final Function<? super T, Item> render;
    private final MutableState<T> value;
    private BiConsumer<Player, T> onChange = (player, option) -> { };

    private Cycle(List<T> options, Function<? super T, Item> render, MutableState<T> value) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("A cycle needs at least one option");
        }
        this.options = new ArrayList<>(options);
        this.render = Objects.requireNonNull(render, "render");
        this.value = value == null ? State.of(options.get(0)) : value;
    }

    public static <T> Cycle<T> of(List<T> options, Function<? super T, Item> render) {
        return new Cycle<>(options, render, null);
    }

    public static <T> Cycle<T> of(List<T> options, Function<? super T, Item> render, MutableState<T> value) {
        return new Cycle<>(options, render, Objects.requireNonNull(value, "value"));
    }

    public Cycle<T> onChange(BiConsumer<Player, T> action) {
        onChange = Objects.requireNonNull(action, "action");
        return this;
    }

    public T value() {
        return value.get();
    }

    public Cycle<T> value(T option) {
        if (!options.contains(option)) {
            throw new IllegalArgumentException(option + " is not one of " + options);
        }
        value.set(option);
        return this;
    }

    public T next() {
        return step(1);
    }

    public T previous() {
        return step(-1);
    }

    @Override
    protected Item render() {
        return render.apply(value.get());
    }

    @Override
    protected void click(Player player, Click click) {
        onChange.accept(player, click.isRight() ? previous() : next());
    }

    private T step(int distance) {
        T option = options.get(Math.floorMod(options.indexOf(value.get()) + distance, options.size()));
        value.set(option);
        return option;
    }
}
