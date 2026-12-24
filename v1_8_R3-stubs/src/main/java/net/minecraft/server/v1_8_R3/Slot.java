package net.minecraft.server.v1_8_R3;

public class Slot {

    public final IInventory inventory;
    public int rawSlotIndex;

    public Slot(IInventory inventory, int index, int x, int y) {
        this.inventory = inventory;
    }

    public native ItemStack a(int amount);

    public native ItemStack getItem();
}
