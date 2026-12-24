package com.itsmavey.guitoolkit.platform;

import org.bukkit.entity.Player;

/**
 * One way of asking a player for text.
 */
@FunctionalInterface
public interface PromptProvider {

    /**
     * Asks once. Exactly one method of the listener is called, on the main thread, unless the prompt is closed first.
     */
    OpenPrompt open(Player player, Prompt prompt, Listener listener);

    interface Listener {

        void answered(String text);

        void dismissed();
    }

    /**
     * Removes the prompt from the player's screen without telling the listener.
     */
    @FunctionalInterface
    interface OpenPrompt {

        void close();
    }
}
