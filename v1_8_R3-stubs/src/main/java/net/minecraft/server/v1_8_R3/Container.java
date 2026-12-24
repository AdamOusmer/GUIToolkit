package net.minecraft.server.v1_8_R3;

import org.bukkit.inventory.InventoryView;

import java.util.List;

public abstract class Container {

    public List b;
    public List c;
    public int windowId;
    public boolean checkReachable;

    public Container() {
    }

    public abstract InventoryView getBukkitView();

    public abstract boolean a(EntityHuman human);

    public native void a(EntityHuman human, boolean acceptsClicks);

    protected native Slot a(Slot slot);

    public native List a();

    public native void addSlotListener(ICrafting crafting);

    public native Slot getSlot(int index);
}
