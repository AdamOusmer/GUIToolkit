package com.itsmavey.guitoolkit.platform;

/**
 * Receives what players do in special windows other than clicking slots. Called on the main thread.
 */
public interface WindowInput {

    void renamed(String text);

    void tradeSelected(int index);

    void effectsChosen(int primary, int secondary);
}
