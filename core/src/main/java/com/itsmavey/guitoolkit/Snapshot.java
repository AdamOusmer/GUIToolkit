package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.state.Observer;
import com.itsmavey.guitoolkit.state.Signal;
import com.itsmavey.guitoolkit.state.State;

/**
 * Reads its source once per drawing pass, however many elements ask for it.
 */
final class Snapshot<T> implements State<T>, Attachment {

    private final MenuView view;
    private final State<T> source;
    private final Signal signal = new Signal();
    private final Observer observer = new Observer(this::sourceChanged);
    private T value;
    private int readInPass;

    Snapshot(MenuView view, State<T> source) {
        this.view = view;
        this.source = source;
    }

    @Override
    public T get() {
        signal.read();
        int pass = view.currentPass();
        if (pass == 0 || pass != readInPass) {
            value = observer.observe(source::get);
            readInPass = pass;
        }
        return value;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
        observer.release();
        value = null;
        readInPass = 0;
    }

    private void sourceChanged() {
        view.onMainThread(() -> {
            readInPass = 0;
            signal.changed();
        });
    }
}
