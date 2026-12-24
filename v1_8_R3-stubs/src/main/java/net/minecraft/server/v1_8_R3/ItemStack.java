package net.minecraft.server.v1_8_R3;

public class ItemStack {

    ItemStack() {
    }

    public static native boolean matches(ItemStack first, ItemStack second);

    public native ItemStack cloneItemStack();

    public native boolean hasTag();

    public native NBTTagCompound getTag();

    public native void setTag(NBTTagCompound tag);
}
