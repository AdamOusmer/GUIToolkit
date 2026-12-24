package com.itsmavey.guitoolkit.state;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StateTest {

    @Test
    public void fixedAlwaysReturnsTheSameValue() {
        State<String> state = State.fixed("constant");

        assertEquals("constant", state.get());
        assertEquals("constant", state.get());
    }

    @Test
    public void computedCallsTheSourceEveryTime() {
        int[] calls = {0};
        State<Integer> state = State.computed(() -> ++calls[0]);

        assertEquals(1, (int) state.get());
        assertEquals(2, (int) state.get());
    }

    @Test
    public void lazyComputesOnlyOnceOnTheFirstGet() {
        int[] calls = {0};
        State<Integer> state = State.lazy(() -> ++calls[0]);

        assertEquals(1, (int) state.get());
        assertEquals(1, (int) state.get());
        assertEquals(1, calls[0]);
    }

    @Test
    public void mapTransformsTheValueReadFromTheSource() {
        State<Integer> length = State.fixed("hello").map(String::length);

        assertEquals(5, (int) length.get());
    }

    @Test
    public void mutableStateSkipsListenersWhenSetToTheSameValue() {
        MutableState<Integer> state = State.of(5);
        int[] calls = {0};
        state.onChange(value -> calls[0]++);

        state.set(5);

        assertEquals(0, calls[0]);
    }

    @Test
    public void mutableStateNotifiesListenersWhenTheValueChanges() {
        MutableState<Integer> state = State.of(5);
        int[] seen = {-1};
        state.onChange(value -> seen[0] = value);

        state.set(6);

        assertEquals(6, seen[0]);
    }

    @Test
    public void updateAppliesTheGivenFunctionAndReturnsTheNewValue() {
        MutableState<Integer> state = State.of(5);

        int result = state.update(value -> value + 1);

        assertEquals(6, result);
        assertEquals(6, (int) state.get());
    }

    @Test
    public void cancellingTheSubscriptionStopsFurtherNotifications() {
        MutableState<Integer> state = State.of(0);
        int[] calls = {0};
        Subscription subscription = state.onChange(value -> calls[0]++);

        state.set(1);
        subscription.cancel();
        state.set(2);

        assertEquals(1, calls[0]);
    }

    @Test
    public void anObserverIsNotifiedWhenAStateItReadChanges() {
        MutableState<Integer> state = State.of(1);
        int[] notifications = {0};
        Observer observer = new Observer(() -> notifications[0]++);

        observer.observe(state::get);
        state.set(2);

        assertEquals(1, notifications[0]);
    }

    @Test
    public void releasingAnObserverStopsItsNotifications() {
        MutableState<Integer> state = State.of(1);
        int[] notifications = {0};
        Observer observer = new Observer(() -> notifications[0]++);

        observer.observe(state::get);
        observer.release();
        state.set(2);

        assertEquals(0, notifications[0]);
    }

    @Test
    public void reObservingDropsDependenciesThatAreNoLongerRead() {
        MutableState<Integer> first = State.of(1);
        MutableState<Integer> second = State.of(1);
        int[] notifications = {0};
        Observer observer = new Observer(() -> notifications[0]++);

        observer.observe(first::get);
        observer.observe(second::get);

        first.set(2);
        assertEquals(0, notifications[0]);

        second.set(2);
        assertEquals(1, notifications[0]);
    }

    @Test
    public void aNestedObserverTracksOnlyItsOwnReadsAndTheOuterOneKeepsTrackingItsOwn() {
        MutableState<Integer> inner = State.of(1);
        MutableState<Integer> outer = State.of(1);
        int[] innerNotifications = {0};
        int[] outerNotifications = {0};
        Observer innerObserver = new Observer(() -> innerNotifications[0]++);
        Observer outerObserver = new Observer(() -> outerNotifications[0]++);

        outerObserver.observe(() -> {
            innerObserver.observe(inner::get);
            return outer.get();
        });

        inner.set(2);
        assertEquals(1, innerNotifications[0]);
        assertEquals(0, outerNotifications[0]);

        outer.set(2);
        assertEquals(1, innerNotifications[0]);
        assertEquals(1, outerNotifications[0]);
    }

    @Test
    public void ofStartsWithTheGivenInitialValue() {
        MutableState<String> state = State.of("start");

        assertEquals("start", state.get());
    }
}
