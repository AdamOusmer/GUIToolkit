package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;

import java.util.Objects;

/**
 * Shows a value from 0 to 1. Players cannot change it.
 */
public final class ProgressBar implements Component {

    private final Bar bar;
    private final State<Double> value;

    private ProgressBar(Bar bar, State<Double> value) {
        this.bar = bar;
        this.value = Objects.requireNonNull(value, "value");
    }

    public static ProgressBar horizontal(int length, Item filled, Item empty, State<Double> value) {
        return new ProgressBar(new Bar(Direction.HORIZONTAL, length, filled, empty), value);
    }

    public static ProgressBar vertical(int length, Item filled, Item empty, State<Double> value) {
        return new ProgressBar(new Bar(Direction.VERTICAL, length, filled, empty), value);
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
            bar.place(pane, step, bar.button(step, value));
        }
    }
}
