package org.bukkit.craftbukkit.v1_8_R3.inventory;

import net.minecraft.server.v1_8_R3.ItemStack;

public class CraftItemStack extends org.bukkit.inventory.ItemStack {

    CraftItemStack() {
    }

    public static native ItemStack asNMSCopy(org.bukkit.inventory.ItemStack stack);

    public static native CraftItemStack asCraftMirror(ItemStack stack);
}
