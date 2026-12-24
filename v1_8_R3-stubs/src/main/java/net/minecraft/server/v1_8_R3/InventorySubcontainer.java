package net.minecraft.server.v1_8_R3;

import org.bukkit.craftbukkit.v1_8_R3.entity.CraftHumanEntity;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;

public class InventorySubcontainer implements IInventory {

    public InventorySubcontainer(String name, boolean flag, int size) {
    }

    public native ItemStack[] getContents();

    public native void onOpen(CraftHumanEntity crafthumanentity);

    public native void onClose(CraftHumanEntity crafthumanentity);

    public native List getViewers();

    public native InventoryHolder getOwner();

    public native void setMaxStackSize(int i);

    public native ItemStack getItem(int i);

    public native ItemStack splitStack(int i, int j);

    public native ItemStack splitWithoutUpdate(int i);

    public native void setItem(int i, ItemStack itemstack);

    public native int getSize();

    public native int getMaxStackSize();

    public native boolean a(EntityHuman entityhuman);

    public native void startOpen(EntityHuman entityhuman);

    public native void closeContainer(EntityHuman entityhuman);

    public native boolean b(int i, ItemStack itemstack);

    public native int getProperty(int i);

    public native void b(int i, int j);

    public native int g();

    public native void l();

    public native void update();
}
