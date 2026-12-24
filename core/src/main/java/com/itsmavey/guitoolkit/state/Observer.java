package com.itsmavey.guitoolkit.state;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Runs an action whenever a state read by its last {@link #observe} call changes.
 */
public final class Observer {

    private static final ThreadLocal<Observer> CURRENT = new ThreadLocal<>();

    private final Runnable onChange;
    private final List<Signal> sources = new ArrayList<>();

    public Observer(Runnable onChange) {
        this.onChange = Objects.requireNonNull(onChange, "onChange");
    }

    public <T> T observe(Supplier<T> computation) {
        release();
        Observer outer = CURRENT.get();
        CURRENT.set(this);
        try {
            return computation.get();
        } finally {
            if (outer == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(outer);
            }
        }
    }

    public void release() {
        for (Signal source : sources) {
            source.forget(this);
        }
        sources.clear();
    }

    static Observer current() {
        return CURRENT.get();
    }

    void reading(Signal source) {
        sources.add(source);
    }

    void changed() {
        onChange.run();
    }
}
