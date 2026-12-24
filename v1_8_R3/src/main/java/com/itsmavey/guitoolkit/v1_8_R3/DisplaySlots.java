package com.itsmavey.guitoolkit.v1_8_R3;

import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.IInventory;
import net.minecraft.server.v1_8_R3.Slot;

/**
 * Slots without any crafting or anvil logic, whose items are not dropped when the window closes.
 */
final class DisplaySlots {

    private DisplaySlots() {
    }

    static void replace(Container container, int first, IInventory inventory) {
        for (int index = 0; index < inventory.getSize(); index++) {
            replace(container, first + index, new Slot(inventory, index, 0, 0));
        }
    }

    static void replace(Container container, int position, Slot slot) {
        slot.rawSlotIndex = position;
        container.c.set(position, slot);
    }
}
