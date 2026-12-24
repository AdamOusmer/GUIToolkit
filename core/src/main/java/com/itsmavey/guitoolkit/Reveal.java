package com.itsmavey.guitoolkit;

import org.bukkit.Sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Hides a menu when it opens and uncovers it step by step. Clicks are ignored until it is done.
 */
public final class Reveal {

    private final BiFunction<Integer, Integer, List<List<Integer>>> order;
    private int interval = 1;
    private Sound sound;

    private Reveal(BiFunction<Integer, Integer, List<List<Integer>>> order) {
        this.order = order;
    }

    public static Reveal rows() {
        return new Reveal((columns, rows) -> {
            List<List<Integer>> steps = new ArrayList<>();
            for (int y = 0; y < rows; y++) {
                List<Integer> step = new ArrayList<>();
                for (int x = 0; x < columns; x++) {
                    step.add(y * columns + x);
                }
                steps.add(step);
            }
            return steps;
        });
    }

    public static Reveal columns() {
        return new Reveal((columns, rows) -> {
            List<List<Integer>> steps = new ArrayList<>();
            for (int x = 0; x < columns; x++) {
                List<Integer> step = new ArrayList<>();
                for (int y = 0; y < rows; y++) {
                    step.add(y * columns + x);
                }
                steps.add(step);
            }
            return steps;
        });
    }

    public static Reveal cellByCell() {
        return new Reveal((columns, rows) -> single(sequence(columns, rows, false)));
    }

    /**
     * Like {@link #cellByCell()}, but every second row runs backwards.
     */
    public static Reveal snake() {
        return new Reveal((columns, rows) -> single(sequence(columns, rows, true)));
    }

    public static Reveal random() {
        return new Reveal((columns, rows) -> {
            List<Integer> cells = sequence(columns, rows, false);
            Collections.shuffle(cells);
            return single(cells);
        });
    }

    public Reveal every(int ticks) {
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be at least 1, got " + ticks);
        }
        interval = ticks;
        return this;
    }

    public Reveal sound(Sound sound) {
        this.sound = sound;
        return this;
    }

    int interval() {
        return interval;
    }

    Sound sound() {
        return sound;
    }

    List<List<Integer>> steps(int columns, int rows) {
        return order.apply(columns, rows);
    }

    private static List<Integer> sequence(int columns, int rows, boolean alternate) {
        List<Integer> cells = new ArrayList<>(columns * rows);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                cells.add(y * columns + (alternate && y % 2 == 1 ? columns - 1 - x : x));
            }
        }
        return cells;
    }

    private static List<List<Integer>> single(List<Integer> cells) {
        List<List<Integer>> steps = new ArrayList<>(cells.size());
        for (Integer cell : cells) {
            steps.add(Collections.singletonList(cell));
        }
        return steps;
    }
}
