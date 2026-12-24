package net.minecraft.server.v1_8_R3;

public class MojangsonParser {

    MojangsonParser() {
    }

    public static native NBTTagCompound parse(String text) throws MojangsonParseException;
}
