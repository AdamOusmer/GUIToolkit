package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.state.Observer;
import com.itsmavey.guitoolkit.state.State;

import java.util.function.Consumer;

final class Follower<T> implements Attachment {

    private final MenuView view;
    private final State<T> state;
    private final Consumer<? super T> action;
    private final Observer observer = new Observer(this::changed);

    Follower(MenuView view, State<T> state, Consumer<? super T> action) {
        this.view = view;
        this.state = state;
        this.action = action;
    }

    @Override
    public void start() {
        view.menus().guard("follow a state in " + view, () -> action.accept(observer.observe(state::get)));
    }

    @Override
    public void stop() {
        observer.release();
    }

    private void changed() {
        view.onMainThread(() -> {
            if (view.isLive()) {
                start();
            }
        });
    }
}
