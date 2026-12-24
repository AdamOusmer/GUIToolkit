package net.minecraft.server.v1_8_R3;

import org.bukkit.inventory.InventoryView;

public class ContainerBeacon extends Container {

    public ContainerBeacon(IInventory playerInventory, IInventory beacon) {
        super();
    }

    public native InventoryView getBukkitView();

    public native boolean a(EntityHuman human);
}
