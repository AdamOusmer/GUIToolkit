package com.itsmavey.guitoolkit;

public enum Direction {

    HORIZONTAL,
    VERTICAL;

    /**
     * The x coordinate of the given step when walking an area of this width and height in this direction.
     */
    int x(int step, int width, int height) {
        return this == HORIZONTAL ? step % width : step / height;
    }

    int y(int step, int width, int height) {
        return this == HORIZONTAL ? step / width : step % height;
    }
}
