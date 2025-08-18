package com.itsmavey.gUIToolkit.Pane;

import org.bukkit.event.inventory.InventoryType;

public enum Types {
    CHEST(3, 9),
    DOUBLE_CHEST(6, 9),
    DISPENSER(3, 3),
    DROPPER(3, 3),
    FURNACE(1, 2),
    WORKBENCH(3, 3),
    HOPPER(1, 5),
    PLAYER(4, 9);

    private final int rows;
    private final int columns;

    Types(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public InventoryType toBukkitType() {
        if (this.name().contains("CHEST")) {
            return InventoryType.CHEST;
        }

        return InventoryType.valueOf(this.name());
    }

    public int getSize() {
        return rows * columns;
    }

}