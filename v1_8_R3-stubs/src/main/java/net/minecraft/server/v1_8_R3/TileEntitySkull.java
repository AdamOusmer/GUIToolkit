package net.minecraft.server.v1_8_R3;

import com.google.common.base.Predicate;
import com.mojang.authlib.GameProfile;

public class TileEntitySkull extends TileEntity {

    TileEntitySkull() {
    }

    public static native void b(GameProfile profile, Predicate<GameProfile> callback);
}
