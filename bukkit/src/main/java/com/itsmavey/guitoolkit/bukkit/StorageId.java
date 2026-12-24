package com.itsmavey.guitoolkit.bukkit;

import java.util.Objects;
import java.util.regex.Pattern;

final class StorageId {

    private static final Pattern ALLOWED = Pattern.compile("[A-Za-z0-9_-]+");

    private StorageId() {
    }

    static String fileName(String id) {
        Objects.requireNonNull(id, "id");
        if (!ALLOWED.matcher(id).matches()) {
            throw new IllegalArgumentException("A storage id may only contain letters, digits, - and _, got " + id);
        }
        return id + ".dat";
    }
}
