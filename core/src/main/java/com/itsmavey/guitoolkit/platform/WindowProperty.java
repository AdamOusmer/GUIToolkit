package com.itsmavey.guitoolkit.platform;

/**
 * The progress bars and numbers a 1.8 client draws in special windows.
 */
public enum WindowProperty {

    FURNACE_BURN_TIME(WindowType.FURNACE, 0),
    FURNACE_FUEL_TIME(WindowType.FURNACE, 1),
    FURNACE_COOK_TIME(WindowType.FURNACE, 2),
    FURNACE_COOK_TOTAL(WindowType.FURNACE, 3),
    BREWING_TIME(WindowType.BREWING_STAND, 0),
    ENCHANTING_TOP_LEVEL(WindowType.ENCHANTING_TABLE, 0),
    ENCHANTING_MIDDLE_LEVEL(WindowType.ENCHANTING_TABLE, 1),
    ENCHANTING_BOTTOM_LEVEL(WindowType.ENCHANTING_TABLE, 2),
    ANVIL_COST(WindowType.ANVIL, 0),
    BEACON_LEVELS(WindowType.BEACON, 0),
    BEACON_PRIMARY_EFFECT(WindowType.BEACON, 1),
    BEACON_SECONDARY_EFFECT(WindowType.BEACON, 2);

    private final WindowType window;
    private final int id;

    WindowProperty(WindowType window, int id) {
        this.window = window;
        this.id = id;
    }

    public WindowType window() {
        return window;
    }

    public int id() {
        return id;
    }
}
