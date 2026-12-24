package com.itsmavey.guitoolkit.state;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Something an {@link Observer} can depend on. Call {@link #read()} when the value is used and {@link #changed()} after it changes.
 */
public final class Signal {

    private final Set<Observer> observers = ConcurrentHashMap.newKeySet();

    public void read() {
        Observer observer = Observer.current();
        if (observer != null && observers.add(observer)) {
            observer.reading(this);
        }
    }

    public void changed() {
        for (Observer observer : observers) {
            observer.changed();
        }
    }

    void forget(Observer observer) {
        observers.remove(observer);
    }
}
