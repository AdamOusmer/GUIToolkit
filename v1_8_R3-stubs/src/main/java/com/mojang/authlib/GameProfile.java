package com.mojang.authlib;

import com.mojang.authlib.properties.PropertyMap;

import java.util.UUID;

public class GameProfile {

    public GameProfile(UUID id, String name) {
    }

    public native PropertyMap getProperties();
}
