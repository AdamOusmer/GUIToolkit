package net.minecraft.server.v1_8_R3;

import java.io.DataInput;
import java.io.DataOutput;

public abstract class NBTBase {

    protected NBTBase() {
    }

    abstract void write(DataOutput output);

    abstract void load(DataInput input, int depth, NBTReadLimiter limiter);

    public abstract String toString();

    public abstract byte getTypeId();

    public abstract NBTBase clone();
}
