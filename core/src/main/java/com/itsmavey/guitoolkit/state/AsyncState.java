package com.itsmavey.guitoolkit.state;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * Holds a placeholder until its future completes. Results are published through the given executor.
 */
public final class AsyncState<T> implements State<T> {

    private final T placeholder;
    private final Supplier<? extends CompletableFuture<? extends T>> source;
    private final Executor publisher;
    private final MutableState<Outcome<T>> outcome = State.of(null);
    private volatile Object currentLoad;

    public AsyncState(T placeholder, Supplier<? extends CompletableFuture<? extends T>> source, Executor publisher) {
        this.placeholder = placeholder;
        this.source = Objects.requireNonNull(source, "source");
        this.publisher = Objects.requireNonNull(publisher, "publisher");
        reload();
    }

    @Override
    public T get() {
        Outcome<T> result = outcome.get();
        return result == null || result.failure != null ? placeholder : result.value;
    }

    public boolean isLoading() {
        return outcome.get() == null;
    }

    public Optional<Throwable> failure() {
        Outcome<T> result = outcome.get();
        return result == null ? Optional.empty() : Optional.ofNullable(result.failure);
    }

    public void reload() {
        Object load = new Object();
        currentLoad = load;
        outcome.set(null);
        source.get().whenComplete((value, failure) -> publisher.execute(() -> {
            if (currentLoad == load) {
                outcome.set(new Outcome<>(value, cause(failure)));
            }
        }));
    }

    private static Throwable cause(Throwable failure) {
        return failure instanceof CompletionException && failure.getCause() != null ? failure.getCause() : failure;
    }

    private static final class Outcome<T> {

        private final T value;
        private final Throwable failure;

        private Outcome(T value, Throwable failure) {
            this.value = value;
            this.failure = failure;
        }
    }
}
