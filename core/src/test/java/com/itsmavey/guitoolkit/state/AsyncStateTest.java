package com.itsmavey.guitoolkit.state;

import org.junit.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AsyncStateTest {

    private final Executor directExecutor = Runnable::run;

    @Test
    public void startsWithThePlaceholderWhileLoading() {
        CompletableFuture<String> future = new CompletableFuture<>();
        AsyncState<String> state = new AsyncState<>("placeholder", () -> future, directExecutor);

        assertTrue(state.isLoading());
        assertEquals("placeholder", state.get());
        assertFalse(state.failure().isPresent());
    }

    @Test
    public void completesWithTheValueOnceTheFutureCompletes() {
        CompletableFuture<String> future = new CompletableFuture<>();
        AsyncState<String> state = new AsyncState<>("placeholder", () -> future, directExecutor);

        future.complete("done");

        assertFalse(state.isLoading());
        assertEquals("done", state.get());
        assertFalse(state.failure().isPresent());
    }

    @Test
    public void aFailureKeepsThePlaceholderAndExposesTheFailure() {
        CompletableFuture<String> future = new CompletableFuture<>();
        AsyncState<String> state = new AsyncState<>("placeholder", () -> future, directExecutor);
        RuntimeException failure = new RuntimeException("boom");

        future.completeExceptionally(failure);

        assertFalse(state.isLoading());
        assertEquals("placeholder", state.get());
        assertEquals(failure, state.failure().get());
    }

    @Test
    public void reloadIgnoresAnOlderResultThatCompletesLate() {
        CompletableFuture<String>[] futures = new CompletableFuture[2];
        int[] calls = {0};
        Supplier<CompletableFuture<String>> source = () -> futures[calls[0]++] = new CompletableFuture<>();
        AsyncState<String> state = new AsyncState<>("placeholder", source, directExecutor);

        state.reload();
        futures[1].complete("second");
        assertEquals("second", state.get());

        futures[0].complete("first");
        assertEquals("second", state.get());
        assertFalse(state.isLoading());
    }

    @Test
    public void reloadGoesBackToLoadingUntilTheNewResultArrives() {
        CompletableFuture<String>[] futures = new CompletableFuture[2];
        int[] calls = {0};
        Supplier<CompletableFuture<String>> source = () -> futures[calls[0]++] = new CompletableFuture<>();
        AsyncState<String> state = new AsyncState<>("placeholder", source, directExecutor);
        futures[0].complete("first");
        assertEquals("first", state.get());

        state.reload();

        assertTrue(state.isLoading());
        assertEquals("placeholder", state.get());

        futures[1].complete("second");
        assertEquals("second", state.get());
    }

    @Test
    public void thePublisherExecutorReceivesTheCompletion() {
        CompletableFuture<String> future = new CompletableFuture<>();
        int[] published = {0};
        Executor counting = task -> {
            published[0]++;
            task.run();
        };
        AsyncState<String> state = new AsyncState<>("placeholder", () -> future, counting);

        future.complete("done");

        assertEquals(1, published[0]);
        assertEquals("done", state.get());
    }
}
