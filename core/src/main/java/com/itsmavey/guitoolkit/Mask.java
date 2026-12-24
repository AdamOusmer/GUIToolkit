package com.itsmavey.guitoolkit;

import java.util.Arrays;

final class Mask {

    static final char EMPTY = ' ';

    private final char[] keys;

    private Mask(char[] keys) {
        this.keys = keys;
    }

    static Mask parse(int width, int height, String... rows) {
        if (rows.length != height) {
            throw new IllegalArgumentException("The layout needs " + height + " rows, got " + rows.length);
        }
        StringBuilder keys = new StringBuilder(width * height);
        for (int y = 0; y < rows.length; y++) {
            if (rows[y].length() != width) {
                throw new IllegalArgumentException("Layout row " + y + " needs " + width + " characters: \"" + rows[y] + "\"");
            }
            keys.append(rows[y]);
        }
        return new Mask(keys.toString().toCharArray());
    }

    int[] cells(char key) {
        if (key == EMPTY) {
            throw new IllegalArgumentException("A space marks cells that stay empty and cannot be bound");
        }
        int[] cells = new int[keys.length];
        int count = 0;
        for (int cell = 0; cell < keys.length; cell++) {
            if (keys[cell] == key) {
                cells[count++] = cell;
            }
        }
        if (count == 0) {
            throw new IllegalArgumentException("The layout has no '" + key + "' cells");
        }
        return Arrays.copyOf(cells, count);
    }
}
