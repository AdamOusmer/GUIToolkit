package com.itsmavey.guitoolkit;

import java.util.Objects;

/**
 * Names an element of a menu, so that code which only has the {@link MenuView} can find it. Keep it in a constant.
 */
public final class Ref<E extends Element> {

    private final String name;

    private Ref(String name) {
        this.name = name;
    }

    public static <E extends Element> Ref<E> named(String name) {
        return new Ref<>(Objects.requireNonNull(name, "name"));
    }

    @Override
    public String toString() {
        return name;
    }
}
