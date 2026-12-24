package com.itsmavey.guitoolkit.state;

import java.util.Objects;
import java.util.function.Supplier;

final class LazyState<T> implements State<T> {

    private Supplier<? extends T> source;
    private T value;

    LazyState(Supplier<? extends T> source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    @Override
    public synchronized T get() {
        if (source != null) {
            value = source.get();
            source = null;
        }
        return value;
    }
}
