package net.minecraft.server.v1_8_R3;

import org.bukkit.inventory.InventoryView;

public class ContainerAnvil extends Container {

    public ContainerAnvil(PlayerInventory playerInventory, World world, BlockPosition position, EntityHuman human) {
        super();
    }

    public native void e();

    public native void a(String text);

    public native InventoryView getBukkitView();

    public native boolean a(EntityHuman human);
}
