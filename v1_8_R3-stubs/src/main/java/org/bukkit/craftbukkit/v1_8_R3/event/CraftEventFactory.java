package org.bukkit.craftbukkit.v1_8_R3.event;

import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.EntityPlayer;

public class CraftEventFactory {

    public static native Container callInventoryOpenEvent(EntityPlayer player, Container container);
}
