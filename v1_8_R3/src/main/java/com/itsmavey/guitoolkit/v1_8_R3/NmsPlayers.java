package com.itsmavey.guitoolkit.v1_8_R3;

import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.PacketPlayOutSetSlot;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

final class NmsPlayers {

    private static final int PLAYER_WINDOW = 0;
    private static final int FIRST_HOTBAR_SLOT = 36;

    private NmsPlayers() {
    }

    static EntityPlayer handle(Player player) {
        return ((CraftPlayer) player).getHandle();
    }

    /**
     * Only this player's client sees the item, until its inventory is updated.
     */
    static void showInHand(Player player, ItemStack stack) {
        int held = FIRST_HOTBAR_SLOT + player.getInventory().getHeldItemSlot();
        handle(player).playerConnection.sendPacket(new PacketPlayOutSetSlot(PLAYER_WINDOW, held, stack));
    }
}
