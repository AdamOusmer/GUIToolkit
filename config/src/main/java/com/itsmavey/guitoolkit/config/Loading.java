package com.itsmavey.guitoolkit.config;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * One run of reading menu files. Menus may refer to each other in any order, so references are checked at the end.
 */
final class Loading {

    private final Extensions extensions;
    private final Map<String, MenuConfigException> references = new LinkedHashMap<>();
    private final Set<String> fields = new HashSet<>();

    Loading(Extensions extensions) {
        this.extensions = extensions;
    }

    Extensions extensions() {
        return extensions;
    }

    boolean claimField(String name) {
        return fields.add(name);
    }

    void refer(String menu, MenuConfigException ifMissing) {
        references.putIfAbsent(menu, ifMissing);
    }

    void checkReferences(Set<String> menus) {
        references.forEach((menu, ifMissing) -> {
            if (!menus.contains(menu)) {
                throw ifMissing;
            }
        });
    }
}
