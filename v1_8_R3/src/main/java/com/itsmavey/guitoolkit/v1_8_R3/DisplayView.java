package com.itsmavey.guitoolkit.v1_8_R3;

import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventory;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventoryView;

final class DisplayView {

    private DisplayView() {
    }

    static CraftInventoryView of(EntityPlayer player, InventorySubcontainer display, Container container) {
        return new CraftInventoryView(player.getBukkitEntity(), new CraftInventory(display), container);
    }
}
