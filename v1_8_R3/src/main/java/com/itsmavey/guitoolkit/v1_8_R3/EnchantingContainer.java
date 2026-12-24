package com.itsmavey.guitoolkit.v1_8_R3;

import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import net.minecraft.server.v1_8_R3.Slot;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventoryView;

/**
 * CraftBukkit's own enchanting container has no lapis slot, so the client would show every later slot one place off.
 */
final class EnchantingContainer extends Container {

    private static final int HOTBAR_SIZE = 9;
    private static final int STORAGE_END = 36;

    private final CraftInventoryView view;

    EnchantingContainer(EntityPlayer player, InventorySubcontainer display) {
        this.view = DisplayView.of(player, display, this);
        for (int index = 0; index < display.getSize(); index++) {
            a(new Slot(display, index, 0, 0));
        }
        for (int index = HOTBAR_SIZE; index < STORAGE_END; index++) {
            a(new Slot(player.inventory, index, 0, 0));
        }
        for (int index = 0; index < HOTBAR_SIZE; index++) {
            a(new Slot(player.inventory, index, 0, 0));
        }
    }

    @Override
    public CraftInventoryView getBukkitView() {
        return view;
    }

    @Override
    public boolean a(EntityHuman human) {
        return true;
    }
}
