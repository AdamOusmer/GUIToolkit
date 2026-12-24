package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;

import java.util.Objects;

/**
 * The shared look of {@link Slider} and {@link ProgressBar}: a line of cells filled in proportion to a value from 0 to 1.
 */
final class Bar {

    private final Direction direction;
    private final int length;
    private final Item filled;
    private final Item empty;

    Bar(Direction direction, int length, Item filled, Item empty) {
        if (length < 1) {
            throw new IllegalArgumentException("length must be at least 1, got " + length);
        }
        this.direction = Objects.requireNonNull(direction, "direction");
        this.length = length;
        this.filled = Objects.requireNonNull(filled, "filled");
        this.empty = Objects.requireNonNull(empty, "empty");
    }

    int width() {
        return direction == Direction.HORIZONTAL ? length : 1;
    }

    int height() {
        return direction == Direction.HORIZONTAL ? 1 : length;
    }

    long filledCells(double value) {
        return Math.round(clamp(value) * length);
    }

    Button button(int step, State<Double> value) {
        return Button.of(() -> step < filledCells(value.get()) ? filled : empty);
    }

    /**
     * Vertical bars fill from the bottom up.
     */
    void place(Pane pane, int step, Button button) {
        if (direction == Direction.HORIZONTAL) {
            pane.place(step, 0, button);
        } else {
            pane.place(0, length - 1 - step, button);
        }
    }

    int length() {
        return length;
    }

    static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
