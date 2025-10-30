package com.itsmavey.GUIToolkit.Pane;

import org.bukkit.event.inventory.InventoryType;

public enum Types {
    CHEST(9, 3),
    DOUBLE_CHEST(9, 6),
    DISPENSER(3, 3),
    DROPPER(3, 3),
    FURNACE(2, 1),
    WORKBENCH(3, 3),
    HOPPER(5, 1),
    PLAYER(9, 4),
    ANVIL(3, 3);

    private final int rows;
    private final int columns;

    Types(int columns, int rows) {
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