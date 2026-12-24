package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.platform.Window;
import org.bukkit.inventory.ItemStack;

import java.util.BitSet;
import java.util.List;

/**
 * Draws a view into its window, touching only slots that may have changed.
 */
final class Renderer {

    private final Window window;
    private final Scheduler scheduler;
    private final List<Pane> layers;
    private final Element[] tops;
    private final Element[] visible;
    private final ItemStack[] sent;
    private final BitSet dirty;
    private final BitSet concealed = new BitSet();
    private boolean live;
    private boolean rearranged = true;
    private boolean drawing;
    private boolean requested;
    private boolean distrusted;
    private int pass;

    Renderer(Window window, Scheduler scheduler, List<Pane> layers, int size) {
        this.window = window;
        this.scheduler = scheduler;
        this.layers = layers;
        this.tops = new Element[size];
        this.visible = new Element[size];
        this.sent = new ItemStack[size];
        this.dirty = new BitSet(size);
    }

    void start() {
        live = true;
        dirty.set(0, tops.length);
        flush();
    }

    void stop() {
        live = false;
        restAll();
    }

    void invalidate(int slot) {
        dirty.set(slot);
        request();
    }

    void invalidateAll() {
        dirty.set(0, tops.length);
        request();
    }

    void rearrange() {
        rearranged = true;
        request();
    }

    /**
     * Sends the whole window again once the current event is over.
     */
    void resend() {
        distrusted = true;
        request();
    }

    void conceal(int slot, boolean hidden) {
        concealed.set(slot, hidden);
        invalidate(slot);
    }

    Element visibleAt(int slot) {
        return visible[slot];
    }

    void flush() {
        if (drawing) {
            return;
        }
        requested = false;
        if (!live) {
            return;
        }
        drawing = true;
        pass++;
        try {
            if (rearranged) {
                compose();
            }
            for (int slot = dirty.nextSetBit(0); slot >= 0; slot = dirty.nextSetBit(slot + 1)) {
                dirty.clear(slot);
                draw(slot);
            }
        } finally {
            drawing = false;
        }
        if (distrusted) {
            distrusted = false;
            window.resend();
        }
    }

    /**
     * Identifies the current drawing pass, or 0 between passes.
     */
    int currentPass() {
        return drawing ? pass : 0;
    }

    private void request() {
        if (!live || requested) {
            return;
        }
        requested = true;
        if (drawing) {
            scheduler.later(1, this::flush);
        } else {
            scheduler.soon(this::flush);
        }
    }

    private void compose() {
        rearranged = false;
        restAll();
        for (int slot = 0; slot < tops.length; slot++) {
            tops[slot] = null;
        }
        for (Pane layer : layers) {
            layer.stackOnto(tops);
        }
        dirty.set(0, tops.length);
    }

    private void draw(int slot) {
        Element shown = null;
        ItemStack stack = null;
        for (Element element = concealed.get(slot) ? null : tops[slot]; element != null; element = element.below()) {
            if (shown != null) {
                element.rest();
                continue;
            }
            stack = element.draw();
            if (stack != null || element.ownsEmptySlot()) {
                shown = element;
            }
        }
        visible[slot] = shown;
        if (stack != sent[slot]) {
            sent[slot] = stack;
            window.slot(slot, stack);
        }
    }

    private void restAll() {
        for (Element top : tops) {
            for (Element element = top; element != null; element = element.below()) {
                element.rest();
            }
        }
    }
}
