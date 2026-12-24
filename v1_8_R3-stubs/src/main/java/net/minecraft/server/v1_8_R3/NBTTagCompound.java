package net.minecraft.server.v1_8_R3;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Set;

public class NBTTagCompound extends NBTBase {

    public NBTTagCompound() {
        super();
    }

    native void write(DataOutput output);

    native void load(DataInput input, int depth, NBTReadLimiter limiter);

    public native Set c();

    public native byte getTypeId();

    public native void set(String key, NBTBase value);

    public native void setLong(String key, long value);

    public native void setDouble(String key, double value);

    public native void setString(String key, String value);

    public native void setBoolean(String key, boolean value);

    public native NBTBase get(String key);

    public native boolean hasKey(String key);

    public native long getLong(String key);

    public native double getDouble(String key);

    public native String getString(String key);

    public native NBTTagCompound getCompound(String key);

    public native NBTTagList getList(String key, int type);

    public native boolean getBoolean(String key);

    public native String toString();

    public native NBTBase clone();
}
