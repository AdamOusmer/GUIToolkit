package net.minecraft.server.v1_8_R3;

public class PacketPlayInBlockDig {

    public native EnumPlayerDigType c();

    public enum EnumPlayerDigType {
        DROP_ALL_ITEMS,
        DROP_ITEM
    }
}
