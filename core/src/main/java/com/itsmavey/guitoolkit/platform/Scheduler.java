package com.itsmavey.guitoolkit.platform;

import com.itsmavey.guitoolkit.state.Subscription;

public interface Scheduler {

    boolean isMainThread();

    /**
     * Runs on the main thread once the current event is over, at the latest on the next tick. Other events may come first.
     */
    void soon(Runnable task);

    Subscription later(int ticks, Runnable task);

    Subscription everyTick(Runnable task);

    void async(Runnable task);
}
