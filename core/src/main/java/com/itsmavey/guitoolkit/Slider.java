package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * A bar whose value, from 0 to 1, players set by clicking a cell. Clicking the only filled cell empties it.
 */
public final class Slider implements Component {

    private final Bar bar;
    private MutableState<Double> value = State.of(0.0);
    private BiConsumer<Player, Double> onChange = (player, number) -> { };

    private Slider(Bar bar) {
        this.bar = bar;
    }

    public static Slider horizontal(int length, Item filled, Item empty) {
        return new Slider(new Bar(Direction.HORIZONTAL, length, filled, empty));
    }

    public static Slider vertical(int length, Item filled, Item empty) {
        return new Slider(new Bar(Direction.VERTICAL, length, filled, empty));
    }

    /**
     * Uses this state for the value. Call it before placing the slider.
     */
    public Slider bind(MutableState<Double> value) {
        this.value = Objects.requireNonNull(value, "value");
        return this;
    }

    public Slider onChange(BiConsumer<Player, Double> action) {
        onChange = Objects.requireNonNull(action, "action");
        return this;
    }

    public double value() {
        return value.get();
    }

    public Slider value(double number) {
        value.set(Bar.clamp(number));
        return this;
    }

    @Override
    public int width() {
        return bar.width();
    }

    @Override
    public int height() {
        return bar.height();
    }

    @Override
    public void build(Pane pane) {
        for (int step = 0; step < bar.length(); step++) {
            double target = (step + 1) / (double) bar.length();
            boolean firstCell = step == 0;
            bar.place(pane, step, bar.button(step, value).onClick(player -> {
                value.set(firstCell && bar.filledCells(value.get()) == 1 ? 0.0 : target);
                onChange.accept(player, value.get());
            }));
        }
    }
}
