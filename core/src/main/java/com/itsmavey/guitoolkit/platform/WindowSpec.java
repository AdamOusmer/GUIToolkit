package com.itsmavey.guitoolkit.platform;

/**
 * What a {@link WindowFactory} needs to build a window.
 */
public final class WindowSpec {

    private final WindowType type;
    private final int rows;
    private final String title;
    private final boolean coversPlayerInventory;

    public WindowSpec(WindowType type, int rows, String title, boolean coversPlayerInventory) {
        this.type = type;
        this.rows = rows;
        this.title = title;
        this.coversPlayerInventory = coversPlayerInventory;
    }

    public WindowType type() {
        return type;
    }

    public int rows() {
        return rows;
    }

    public int size() {
        return type.size(rows);
    }

    public String title() {
        return title;
    }

    /**
     * True when both windows look the same apart from their titles.
     */
    public boolean hasShapeOf(WindowSpec other) {
        return type == other.type && rows == other.rows && coversPlayerInventory == other.coversPlayerInventory;
    }

    /**
     * True when slots after {@link #size()} draw over the player's own inventory: three storage rows, then the hotbar.
     * The real inventory must stay untouched.
     */
    public boolean coversPlayerInventory() {
        return coversPlayerInventory;
    }
}
