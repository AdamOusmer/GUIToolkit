package com.itsmavey.guitoolkit;

/**
 * A repeating action that runs only while its menu is on screen. It stops for good when the action throws.
 */
public final class Timer {

    private final Runnable action;
    private int interval;
    private int elapsed;
    private boolean paused;
    private boolean cancelled;

    Timer(int interval, Runnable action) {
        this.action = action;
        every(interval);
    }

    public Timer every(int ticks) {
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be at least 1, got " + ticks);
        }
        interval = ticks;
        elapsed = 0;
        return this;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public void cancel() {
        cancelled = true;
    }

    boolean isCancelled() {
        return cancelled;
    }

    boolean countTick() {
        if (paused || cancelled || ++elapsed < interval) {
            return false;
        }
        elapsed = 0;
        return true;
    }

    void run() {
        action.run();
    }
}
