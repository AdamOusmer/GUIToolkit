package com.itsmavey.guitoolkit.state;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A value a menu can show. A widget that reads a {@link MutableState} while rendering is redrawn when it changes.
 */
@FunctionalInterface
public interface State<T> extends Supplier<T> {

    @Override
    T get();

    static <T> MutableState<T> of(T initial) {
        return new MutableState<>(initial);
    }

    static <T> State<T> fixed(T value) {
        return () -> value;
    }

    static <T> State<T> computed(Supplier<? extends T> source) {
        Objects.requireNonNull(source, "source");
        return source::get;
    }

    static <T> State<T> lazy(Supplier<? extends T> source) {
        return new LazyState<>(source);
    }

    default <R> State<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return () -> mapper.apply(get());
    }
}
