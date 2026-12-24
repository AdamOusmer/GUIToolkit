package com.itsmavey.guitoolkit;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * One thing to do after a player answered a prompt.
 */
public final class Reply {

    private final Step step;
    private final boolean leadsSomewhere;

    private Reply(Step step, boolean leadsSomewhere) {
        this.step = step;
        this.leadsSomewhere = leadsSomewhere;
    }

    public static Reply run(Runnable action) {
        Objects.requireNonNull(action, "action");
        return new Reply((view, askAgain) -> action.run(), false);
    }

    /**
     * Keeps asking, starting from this text.
     */
    public static Reply askAgain(String text) {
        return new Reply((view, askAgain) -> askAgain.accept(text), true);
    }

    public static Reply open(Menu menu) {
        Objects.requireNonNull(menu, "menu");
        return new Reply((view, askAgain) -> view.open(menu), true);
    }

    public static Reply back() {
        return new Reply((view, askAgain) -> view.back(), true);
    }

    public static Reply close() {
        return new Reply((view, askAgain) -> view.close(), true);
    }

    static void run(List<Reply> replies, MenuView view, Consumer<String> askAgain) {
        if (replies.stream().filter(reply -> reply.leadsSomewhere).count() > 1) {
            throw new IllegalArgumentException("Only one reply can say what the player sees next");
        }
        replies.forEach(reply -> reply.step.run(view, askAgain));
    }

    @FunctionalInterface
    private interface Step {

        void run(MenuView view, Consumer<String> askAgain);
    }
}
