package com.itsmavey.guitoolkit.state;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public final class MutableState<T> implements State<T> {

    private final Signal signal = new Signal();
    private final List<Consumer<? super T>> listeners = new CopyOnWriteArrayList<>();
    private volatile T value;

    MutableState(T initial) {
        this.value = initial;
    }

    @Override
    public T get() {
        signal.read();
        return value;
    }

    public void set(T next) {
        if (Objects.equals(value, next)) {
            return;
        }
        value = next;
        signal.changed();
        for (Consumer<? super T> listener : listeners) {
            listener.accept(next);
        }
    }

    public T update(UnaryOperator<T> change) {
        T next = change.apply(value);
        set(next);
        return next;
    }

    public Subscription onChange(Consumer<? super T> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
        return () -> listeners.remove(listener);
    }
}
