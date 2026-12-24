package com.itsmavey.guitoolkit;

import java.util.HashSet;
import java.util.Set;

/**
 * Walks the cells of a pane, wrapping around at both ends. It stands before the first cell until {@link #next()} is called.
 */
public final class SlotIterator {

    private final Pane pane;
    private final Direction direction;
    private final Set<Integer> skipped = new HashSet<>();
    private boolean overwrites;
    private int step = -1;

    SlotIterator(Pane pane, Direction direction) {
        this.pane = pane;
        this.direction = direction;
    }

    public SlotIterator skip(int x, int y) {
        skipped.add(pane.cell(x, y));
        return this;
    }

    /**
     * Also stops at cells that already hold something.
     */
    public SlotIterator overwrite(boolean overwrites) {
        this.overwrites = overwrites;
        return this;
    }

    public SlotIterator next() {
        return move(1);
    }

    public SlotIterator previous() {
        return move(-1);
    }

    public int x() {
        return direction.x(position(), pane.width(), pane.height());
    }

    public int y() {
        return direction.y(position(), pane.width(), pane.height());
    }

    public <E extends Element> E place(E element) {
        return pane.place(x(), y(), element);
    }

    private SlotIterator move(int distance) {
        int count = pane.width() * pane.height();
        int candidate = step < 0 && distance < 0 ? 0 : step;
        for (int tries = 0; tries < count; tries++) {
            candidate = Math.floorMod(candidate + distance, count);
            if (isOpen(candidate)) {
                step = candidate;
                return this;
            }
        }
        throw new IllegalStateException("Every cell is skipped or taken");
    }

    private boolean isOpen(int candidate) {
        int cell = direction.y(candidate, pane.width(), pane.height()) * pane.width()
                + direction.x(candidate, pane.width(), pane.height());
        return pane.hasSlot(cell) && !skipped.contains(cell) && (overwrites || pane.isFree(cell));
    }

    private int position() {
        if (step < 0) {
            throw new IllegalStateException("Call next() or previous() first");
        }
        return step;
    }
}
