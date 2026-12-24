package com.itsmavey.guitoolkit.testing;

import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.state.Subscription;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Runs nothing until the test says so.
 */
public final class TestScheduler implements Scheduler {

    private static final int RUNAWAY_LIMIT = 10_000;

    private final Thread mainThread = Thread.currentThread();
    private final Queue<Runnable> soon = new ArrayDeque<>();
    private final Queue<Runnable> async = new ArrayDeque<>();
    private final List<Delayed> delayed = new ArrayList<>();
    private final List<Runnable> repeating = new ArrayList<>();

    @Override
    public boolean isMainThread() {
        return Thread.currentThread() == mainThread;
    }

    @Override
    public synchronized void soon(Runnable task) {
        soon.add(task);
    }

    @Override
    public Subscription later(int ticks, Runnable task) {
        Delayed entry = new Delayed(ticks, task);
        delayed.add(entry);
        return () -> delayed.remove(entry);
    }

    @Override
    public Subscription everyTick(Runnable task) {
        repeating.add(task);
        return () -> repeating.remove(task);
    }

    @Override
    public void async(Runnable task) {
        async.add(task);
    }

    /**
     * Runs everything waiting for the end of the current event, including what that work schedules in turn.
     */
    public void settle() {
        int runs = 0;
        for (Runnable task = next(); task != null; task = next()) {
            if (++runs > RUNAWAY_LIMIT) {
                throw new AssertionError("Work keeps rescheduling itself");
            }
            task.run();
        }
    }

    public void tick() {
        settle();
        for (Runnable task : new ArrayList<>(repeating)) {
            task.run();
        }
        for (Delayed entry : new ArrayList<>(delayed)) {
            if (--entry.ticks <= 0 && delayed.remove(entry)) {
                entry.task.run();
            }
        }
        settle();
    }

    public void ticks(int count) {
        for (int tick = 0; tick < count; tick++) {
            tick();
        }
    }

    /**
     * Finishes background work on another thread, then settles.
     */
    public void finishAsync() {
        while (!async.isEmpty()) {
            Thread worker = new Thread(async.remove());
            worker.start();
            try {
                worker.join();
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
        settle();
    }

    public int repeatingTasks() {
        return repeating.size();
    }

    public int delayedTasks() {
        return delayed.size();
    }

    private synchronized Runnable next() {
        return soon.poll();
    }

    private static final class Delayed {

        private int ticks;
        private final Runnable task;

        private Delayed(int ticks, Runnable task) {
            this.ticks = ticks;
            this.task = task;
        }
    }
}
