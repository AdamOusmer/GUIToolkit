package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Places items one after another into the free cells of a pane.
 */
public final class Flow {

    private final Pane pane;
    private final Direction direction;
    private int gap;
    private boolean centered;
    private boolean repeated;
    private int[] allowed;

    Flow(Pane pane, Direction direction) {
        this.pane = pane;
        this.direction = direction;
    }

    /**
     * Leaves this many cells empty between two items.
     */
    public Flow gap(int cells) {
        if (cells < 0) {
            throw new IllegalArgumentException("gap cannot be negative, got " + cells);
        }
        gap = cells;
        return this;
    }

    /**
     * Centers each line instead of starting at its beginning.
     */
    public Flow centered() {
        centered = true;
        return this;
    }

    /**
     * Starts over with the first item until every cell is used.
     */
    public Flow repeated() {
        repeated = true;
        return this;
    }

    /**
     * Uses only the cells the layout marks with this key.
     */
    public Flow only(char key) {
        allowed = pane.cells(key);
        return this;
    }

    public void items(Item... items) {
        int lineLength = direction == Direction.HORIZONTAL ? pane.width() : pane.height();
        int lines = direction == Direction.HORIZONTAL ? pane.height() : pane.width();
        int used = 0;
        for (int line = 0; line < lines; line++) {
            List<Integer> open = openCells(line, lineLength);
            int fitting = (open.size() + gap) / (gap + 1);
            int placed = repeated && items.length > 0 ? fitting : Math.min(fitting, items.length - used);
            int start = centered ? (open.size() - (placed + (placed - 1) * gap)) / 2 : 0;
            for (int index = 0; index < placed; index++) {
                pane.place(open.get(start + index * (gap + 1)), Button.of(items[used++ % items.length]));
            }
        }
        if (used < items.length) {
            throw new IllegalStateException("Only " + used + " of " + items.length + " items fit");
        }
    }

    private List<Integer> openCells(int line, int length) {
        List<Integer> open = new ArrayList<>(length);
        for (int step = 0; step < length; step++) {
            int cell = direction == Direction.HORIZONTAL ? line * pane.width() + step : step * pane.width() + line;
            if (pane.isFree(cell) && (allowed == null || Arrays.stream(allowed).anyMatch(own -> own == cell))) {
                open.add(cell);
            }
        }
        return open;
    }
}
