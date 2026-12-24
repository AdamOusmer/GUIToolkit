package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.bukkit.OpenWindows;
import com.itsmavey.guitoolkit.bukkit.ServerWindow;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import org.bukkit.craftbukkit.v1_8_R3.event.CraftEventFactory;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * A window with a container of our own. The server cannot reuse a closed container, so every opening gets a new one.
 */
class SpecialWindow extends ServerWindow {

    private final WindowSpec spec;
    private final ContainerFactory containers;
    private final InventorySubcontainer display;
    private Container container;

    SpecialWindow(Player viewer, WindowSpec spec, OpenWindows openWindows, ContainerFactory containers) {
        super(viewer, spec, openWindows);
        this.spec = spec;
        this.containers = containers;
        this.display = new InventorySubcontainer(spec.title(), false, spec.size());
    }

    @Override
    protected final void show(String title) {
        EntityPlayer player = NmsPlayers.handle(viewer());
        Container opened = CraftEventFactory.callInventoryOpenEvent(player, containers.create(player, display, this::resendDetails));
        if (opened == null) {
            return;
        }
        opened.windowId = player.nextContainerCounter();
        opened.checkReachable = false;
        player.activeContainer = opened;
        container = opened;
        player.playerConnection.sendPacket(OpenWindowPackets.of(opened.windowId, spec, title));
        opened.addSlotListener(player);
    }

    @Override
    protected final void draw(int slot, ItemStack stack) {
        display.setItem(slot, CraftItemStack.asNMSCopy(stack));
    }

    @Override
    public final boolean isOpen() {
        return container != null && NmsPlayers.handle(viewer()).activeContainer == container;
    }

    @FunctionalInterface
    interface ContainerFactory {

        Container create(EntityPlayer player, InventorySubcontainer display, Runnable resendDetails);
    }
}
