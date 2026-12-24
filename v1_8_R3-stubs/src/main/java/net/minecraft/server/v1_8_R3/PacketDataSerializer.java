package net.minecraft.server.v1_8_R3;

import io.netty.buffer.ByteBuf;

import java.io.IOException;

public class PacketDataSerializer extends ByteBuf {

    public PacketDataSerializer(ByteBuf wrapped) {
    }

    public native ByteBuf writeInt(int value);

    public native ItemStack i() throws IOException;
}
