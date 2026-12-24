package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.WindowInput;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.ContainerAnvil;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventoryView;

final class AnvilContainer extends ContainerAnvil {

    private static final BlockPosition ANYWHERE = new BlockPosition(0, 0, 0);

    private final WindowInput input;
    private final Runnable resendDetails;
    private final CraftInventoryView view;

    AnvilContainer(EntityPlayer player, InventorySubcontainer display, WindowInput input, Runnable resendDetails) {
        super(player.inventory, player.world, ANYWHERE, player);
        this.input = input;
        this.resendDetails = resendDetails;
        this.view = DisplayView.of(player, display, this);
        DisplaySlots.replace(this, 0, display);
    }

    /**
     * The server works out the repair result here.
     */
    @Override
    public void e() {
    }

    @Override
    public void a(String typed) {
        input.renamed(typed);
        resendDetails.run();
    }

    @Override
    public CraftInventoryView getBukkitView() {
        return view;
    }
}
