package com.itsmavey.guitoolkit.platform;

import com.itsmavey.guitoolkit.state.State;

@FunctionalInterface
public interface SkinSource {

    /**
     * The base64 texture of a player, given by name or id. Holds null until it is known.
     */
    State<String> textureOf(String owner);
}
