package com.itsmavey.guitoolkit.testing;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import org.bukkit.entity.Player;

/**
 * Stands in for chat, sign and book prompts. Like those, it closes the player's window when it asks.
 */
public final class TestPrompts implements PromptProvider {

    private Prompt prompt;
    private Listener listener;
    private int asked;
    private boolean throwOnOpen;

    @Override
    public OpenPrompt open(Player player, Prompt prompt, Listener listener) {
        if (throwOnOpen) {
            throwOnOpen = false;
            throw new IllegalStateException("This provider was told to fail on its next open");
        }
        player.closeInventory();
        this.prompt = prompt;
        this.listener = listener;
        asked++;
        return () -> {
            if (this.listener == listener) {
                this.listener = null;
            }
        };
    }

    /**
     * The question the player sees, or null.
     */
    public Prompt current() {
        return listener == null ? null : prompt;
    }

    public int asked() {
        return asked;
    }

    /**
     * Makes the next {@link #open} throw, as when a provider this plugin does not control fails.
     */
    public void throwOnNextOpen() {
        throwOnOpen = true;
    }

    public void answer(String text) {
        take().answered(text);
    }

    public void dismiss() {
        take().dismissed();
    }

    private Listener take() {
        if (listener == null) {
            throw new AssertionError("No prompt is open");
        }
        Listener open = listener;
        listener = null;
        return open;
    }
}
