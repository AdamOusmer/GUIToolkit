package com.itsmavey.guitoolkit.config;

import java.util.Collections;
import java.util.List;

@FunctionalInterface
public interface Argument {

    /**
     * Throws an {@link IllegalArgumentException} whose message is shown to the player.
     */
    Object parse(String typed);

    default List<String> suggestions() {
        return Collections.emptyList();
    }
}
