package net.minecraft.server.v1_8_R3;

import org.bukkit.inventory.InventoryView;

public class ContainerMerchant extends Container {

    public ContainerMerchant(PlayerInventory playerInventory, IMerchant merchant, World world) {
        super();
    }

    public native void d(int index);

    public native InventoryView getBukkitView();

    public native boolean a(EntityHuman human);
}
