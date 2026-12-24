package net.minecraft.server.v1_8_R3;

import java.io.DataInput;
import java.io.DataOutput;

public class NBTTagList extends NBTBase {

    public NBTTagList() {
        super();
    }

    native void write(DataOutput output);

    native void load(DataInput input, int depth, NBTReadLimiter limiter);

    public native byte getTypeId();

    public native String toString();

    public native void add(NBTBase value);

    public native boolean isEmpty();

    public native NBTTagCompound get(int index);

    public native String getString(int index);

    public native int size();

    public native NBTBase clone();
}
