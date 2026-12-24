package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/**
 * A number changed by clicking: left adds, right subtracts, and holding shift uses the larger step.
 */
public final class Counter extends Element {

    private final Item item;
    private final MutableState<Integer> value;
    private BiConsumer<Player, Integer> onChange = (player, number) -> { };
    private BiFunction<Item, Integer, Item> render = this::withValueLine;
    private int min = Integer.MIN_VALUE;
    private int max = Integer.MAX_VALUE;
    private int step = 1;
    private int shiftStep = 10;

    private Counter(Item item, MutableState<Integer> value) {
        this.item = Objects.requireNonNull(item, "item");
        this.value = Objects.requireNonNull(value, "value");
    }

    public static Counter of(Item item, int initial) {
        return of(item, State.of(initial));
    }

    public static Counter of(Item item, MutableState<Integer> value) {
        return new Counter(item, value);
    }

    public Counter onChange(BiConsumer<Player, Integer> action) {
        onChange = Objects.requireNonNull(action, "action");
        return this;
    }

    public Counter range(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min " + min + " is above max " + max);
        }
        this.min = min;
        this.max = max;
        return value(value.get());
    }

    public Counter step(int step, int shiftStep) {
        if (step < 1 || shiftStep < 1) {
            throw new IllegalArgumentException("steps must be at least 1, got " + step + " and " + shiftStep);
        }
        this.step = step;
        this.shiftStep = shiftStep;
        return this;
    }

    /**
     * Replaces the default look, which adds a line with the current value to the item's lore.
     */
    public Counter render(BiFunction<Item, Integer, Item> render) {
        this.render = Objects.requireNonNull(render, "render");
        redraw();
        return this;
    }

    public int value() {
        return value.get();
    }

    public Counter value(int number) {
        value.set(clamp(number));
        return this;
    }

    @Override
    protected Item render() {
        return render.apply(item, value.get());
    }

    @Override
    protected void click(Player player, Click click) {
        if (!click.isLeft() && !click.isRight()) {
            return;
        }
        int before = value.get();
        long distance = click.isShift() ? shiftStep : step;
        value(clamp(before + (click.isLeft() ? distance : -distance)));
        if (value.get() != before) {
            onChange.accept(player, value.get());
        }
    }

    private Item withValueLine(Item item, int number) {
        return item.addLore(view().text(Translations.COUNTER_VALUE, number));
    }

    private int clamp(long number) {
        return (int) Math.max(min, Math.min(max, number));
    }
}
