package org.bukkit.craftbukkit.v1_8_R3.inventory;

import net.minecraft.server.v1_8_R3.Container;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;

public class CraftInventoryView extends InventoryView {

    public CraftInventoryView(HumanEntity player, Inventory viewing, Container container) {
        super();
    }

    public native Inventory getTopInventory();

    public native Inventory getBottomInventory();

    public native HumanEntity getPlayer();

    public native InventoryType getType();
}
