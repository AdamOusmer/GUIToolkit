package com.itsmavey.guitoolkit.platform;

/**
 * The named slots of windows that are not a plain grid.
 */
public enum WindowSlot {

    FURNACE_INGREDIENT(WindowType.FURNACE, 0),
    FURNACE_FUEL(WindowType.FURNACE, 1),
    FURNACE_RESULT(WindowType.FURNACE, 2),
    BREWING_LEFT_BOTTLE(WindowType.BREWING_STAND, 0),
    BREWING_MIDDLE_BOTTLE(WindowType.BREWING_STAND, 1),
    BREWING_RIGHT_BOTTLE(WindowType.BREWING_STAND, 2),
    BREWING_INGREDIENT(WindowType.BREWING_STAND, 3),
    ENCHANTING_ITEM(WindowType.ENCHANTING_TABLE, 0),
    ENCHANTING_LAPIS(WindowType.ENCHANTING_TABLE, 1),
    WORKBENCH_RESULT(WindowType.WORKBENCH, 7),
    ANVIL_LEFT(WindowType.ANVIL, 0),
    ANVIL_RIGHT(WindowType.ANVIL, 1),
    ANVIL_RESULT(WindowType.ANVIL, 2),
    BEACON_PAYMENT(WindowType.BEACON, 0),
    MERCHANT_FIRST_COST(WindowType.MERCHANT, 0),
    MERCHANT_SECOND_COST(WindowType.MERCHANT, 1),
    MERCHANT_RESULT(WindowType.MERCHANT, 2);

    private final WindowType window;
    private final int cell;

    WindowSlot(WindowType window, int cell) {
        this.window = window;
        this.cell = cell;
    }

    public WindowType window() {
        return window;
    }

    public int cell() {
        return cell;
    }
}
