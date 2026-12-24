package com.itsmavey.guitoolkit.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Named extensions of one kind. Every name can be used once, including the built-in ones.
 */
public final class Registry<T> {

    private final String kind;
    private final Map<String, T> values = new LinkedHashMap<>();

    Registry(String kind) {
        this.kind = kind;
    }

    public void register(String name, T value) {
        Objects.requireNonNull(value, "value");
        if (values.putIfAbsent(Objects.requireNonNull(name, "name"), value) != null) {
            throw new IllegalStateException("There already is " + kind + " named " + name);
        }
    }

    Optional<T> get(String name) {
        return Optional.ofNullable(values.get(name));
    }
}
