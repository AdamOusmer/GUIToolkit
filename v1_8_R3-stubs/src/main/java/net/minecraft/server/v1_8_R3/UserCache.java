package net.minecraft.server.v1_8_R3;

import com.mojang.authlib.GameProfile;

import java.util.UUID;

public class UserCache {

    UserCache() {
    }

    public native GameProfile a(UUID id);
}
