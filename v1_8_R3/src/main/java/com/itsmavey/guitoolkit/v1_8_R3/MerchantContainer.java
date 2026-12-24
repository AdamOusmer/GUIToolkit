package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.WindowInput;
import net.minecraft.server.v1_8_R3.ContainerMerchant;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventoryView;

final class MerchantContainer extends ContainerMerchant {

    private final WindowInput input;
    private final CraftInventoryView view;

    MerchantContainer(EntityPlayer player, InventorySubcontainer display, WindowInput input) {
        super(player.inventory, new NoMerchant(), player.world);
        this.input = input;
        this.view = DisplayView.of(player, display, this);
        DisplaySlots.replace(this, 0, display);
    }

    @Override
    public void d(int trade) {
        input.tradeSelected(trade);
    }

    @Override
    public boolean a(EntityHuman human) {
        return true;
    }

    @Override
    public CraftInventoryView getBukkitView() {
        return view;
    }
}
