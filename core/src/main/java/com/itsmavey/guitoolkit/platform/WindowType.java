package com.itsmavey.guitoolkit.platform;

import java.util.Arrays;
import java.util.Objects;
import java.util.OptionalInt;

/**
 * The shape of a window. Cells are numbered left to right, top to bottom; a cell without a slot is a hole.
 */
public final class WindowType {

    public static final int HOLE = -1;

    public static final WindowType CHEST = new WindowType("chest", 9, 6, null, HOLE);
    public static final WindowType HOPPER = new WindowType("hopper", 5, 1, null, HOLE);
    public static final WindowType DISPENSER = new WindowType("dispenser", 3, 3, null, HOLE);
    public static final WindowType DROPPER = new WindowType("dropper", 3, 3, null, HOLE);
    public static final WindowType FURNACE = new WindowType("furnace", 3, 1, null, HOLE);
    public static final WindowType BREWING_STAND = new WindowType("brewing_stand", 4, 1, null, HOLE);
    public static final WindowType ENCHANTING_TABLE = new WindowType("enchanting_table", 2, 1, null, HOLE);
    public static final WindowType WORKBENCH = new WindowType("workbench", 4, 3, new int[]{
            1, 2, 3, HOLE,
            4, 5, 6, 0,
            7, 8, 9, HOLE}, 0);
    public static final WindowType ANVIL = new WindowType("anvil", 3, 1, null, 2);
    public static final WindowType BEACON = new WindowType("beacon", 1, 1, null, HOLE);
    public static final WindowType MERCHANT = new WindowType("merchant", 3, 1, null, 2);

    private final String id;
    private final int columns;
    private final int maxRows;
    private final int[] slots;
    private final int clientResult;

    private WindowType(String id, int columns, int maxRows, int[] slots, int clientResult) {
        this.id = id;
        this.columns = columns;
        this.maxRows = maxRows;
        this.slots = slots;
        this.clientResult = clientResult;
    }

    /**
     * Describes a window this library does not know. Register a {@link WindowFactory} for it before opening one.
     */
    public static WindowType custom(String id, int columns, int rows) {
        if (columns < 1 || rows < 1) {
            throw new IllegalArgumentException("A window needs at least one column and row, got " + columns + "x" + rows);
        }
        return new WindowType(Objects.requireNonNull(id, "id"), columns, rows, null, HOLE);
    }

    public String id() {
        return id;
    }

    public int columns() {
        return columns;
    }

    public int maxRows() {
        return maxRows;
    }

    /**
     * Maps each cell of a window with this many rows to its slot.
     */
    public int[] slots(int rows) {
        if (rows < 1 || rows > maxRows || rows != maxRows && !hasVariableRows()) {
            String allowed = hasVariableRows() ? "between 1 and " + maxRows : "exactly " + maxRows;
            throw new IllegalArgumentException("A " + id + " needs " + allowed + " rows, got " + rows);
        }
        if (slots != null) {
            return slots.clone();
        }
        int[] all = new int[columns * rows];
        Arrays.setAll(all, slot -> slot);
        return all;
    }

    public int size(int rows) {
        return Arrays.stream(slots(rows)).max().orElse(HOLE) + 1;
    }

    /**
     * The slot a 1.8 client fills by itself whenever another slot or the typed name changes, until it is sent again.
     */
    public OptionalInt clientResult() {
        return clientResult == HOLE ? OptionalInt.empty() : OptionalInt.of(clientResult);
    }

    @Override
    public String toString() {
        return id;
    }

    private boolean hasVariableRows() {
        return this == CHEST;
    }
}
