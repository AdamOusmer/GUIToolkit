package net.minecraft.server.v1_8_R3;

import java.io.DataInput;
import java.io.DataOutput;

public class NBTTagString extends NBTBase {

    public NBTTagString(String value) {
        super();
    }

    native void write(DataOutput output);

    native void load(DataInput input, int depth, NBTReadLimiter limiter);

    public native byte getTypeId();

    public native String toString();

    public native NBTBase clone();
}
