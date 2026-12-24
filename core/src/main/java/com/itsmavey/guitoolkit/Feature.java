package com.itsmavey.guitoolkit;

/**
 * Behaviour added to every menu of a {@link Menus}, such as click sounds, logging or a cooldown.
 */
public interface Feature {

    default void opened(MenuView view) {
    }

    /**
     * Returns false to swallow the click before any handler sees it.
     */
    default boolean clicked(MenuView view, Click click) {
        return true;
    }

    default void closed(MenuView view) {
    }
}
