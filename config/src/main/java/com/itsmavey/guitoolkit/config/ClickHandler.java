package com.itsmavey.guitoolkit.config;

/**
 * What a click on an item does: a list of actions, or a map with {@code requires}, {@code do} and {@code denied}.
 */
final class ClickHandler {

    private final Requirement allowed;
    private final ActionList actions;
    private final ActionList denied;

    ClickHandler(Settings clicks, String key) {
        if (clicks.isSection(key)) {
            Settings handler = clicks.section(key);
            this.allowed = Requirements.read(handler, "requires");
            this.actions = new ActionList(handler, "do");
            this.denied = new ActionList(handler, "denied");
        } else {
            this.allowed = context -> true;
            this.actions = new ActionList(clicks, key);
            this.denied = ActionList.NONE;
        }
    }

    void run(MenuContext context) {
        if (allowed.test(context)) {
            actions.run(context);
        } else {
            denied.run(context);
        }
    }
}
