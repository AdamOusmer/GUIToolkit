package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.bukkit.OpenWindows;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import net.minecraft.server.v1_8_R3.PacketPlayOutCloseWindow;
import net.minecraft.server.v1_8_R3.PacketPlayOutSetSlot;
import net.minecraft.server.v1_8_R3.PacketPlayOutWindowItems;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

final class NmsOpenWindows implements OpenWindows {

    private static final int PING_TOLERANCE_MILLIS = 250;

    @Override
    public void title(Player viewer, WindowSpec spec, String title) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container container = player.activeContainer;
        player.playerConnection.sendPacket(OpenWindowPackets.of(container.windowId, spec, title));
        player.updateInventory(container);
    }

    @Override
    public void replace(Player viewer, WindowSpec spec, String title) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container container = player.activeContainer;
        container.windowId = player.nextContainerCounter();
        acceptClicksAgain(container, player);
        title(viewer, spec, title);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean send(Player viewer, int slot) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container container = player.activeContainer;
        net.minecraft.server.v1_8_R3.ItemStack stack = container.getSlot(slot).getItem();
        if (net.minecraft.server.v1_8_R3.ItemStack.matches((net.minecraft.server.v1_8_R3.ItemStack) container.b.get(slot), stack)) {
            return false;
        }
        container.b.set(slot, stack == null ? null : stack.cloneItemStack());
        sendAgain(viewer, slot);
        return true;
    }

    @Override
    public void sendAgain(Player viewer, int slot) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container container = player.activeContainer;
        player.playerConnection.sendPacket(new PacketPlayOutSetSlot(container.windowId, slot, container.getSlot(slot).getItem()));
    }

    @Override
    public void property(Player viewer, int id, int value) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        player.setContainerData(player.activeContainer, id, value);
    }

    @Override
    public void closeLate(Player viewer, long millisSinceShown) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        if (millisSinceShown <= player.ping + PING_TOLERANCE_MILLIS) {
            player.playerConnection.sendPacket(new PacketPlayOutCloseWindow(player.activeContainer.windowId));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void showRealInventory(Player viewer) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container own = player.defaultContainer;
        player.playerConnection.sendPacket(new PacketPlayOutWindowItems(own.windowId, own.a()));
    }

    @Override
    public Inventory coverPlayerInventory(Player viewer, ItemStack[] contents) {
        EntityPlayer player = NmsPlayers.handle(viewer);
        Container container = player.activeContainer;
        InventorySubcontainer slots = new InventorySubcontainer("Player", false, contents.length);
        Inventory cover = new CraftInventory(slots);
        cover.setContents(contents);
        DisplaySlots.replace(container, container.c.size() - contents.length, slots);
        player.updateInventory(container);
        return cover;
    }

    /**
     * After refusing a click the server ignores all others until the client confirms it, which it does under the old id.
     */
    private static void acceptClicksAgain(Container container, EntityPlayer player) {
        container.a(player, true);
    }
}
