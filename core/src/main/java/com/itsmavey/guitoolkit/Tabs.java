package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Several contents that share one area, with one visible at a time. Each is built the first time it is selected.
 */
public final class Tabs implements Component {

    private final int width;
    private final int height;
    private final List<Tab> tabs = new ArrayList<>();
    private final MutableState<Integer> selected = State.of(0);
    private Pane area;

    private Tabs(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public static Tabs of(int width, int height) {
        return new Tabs(width, height);
    }

    public Tabs add(Consumer<? super Pane> content) {
        tabs.add(new Tab(Objects.requireNonNull(content, "content")));
        return this;
    }

    public int selected() {
        return selected.get();
    }

    public Tabs select(int index) {
        if (!tab(index).enabled) {
            throw new IllegalStateException("Tab " + index + " is disabled");
        }
        selected.set(index);
        if (area != null) {
            show(index);
        }
        return this;
    }

    /**
     * Disabled tabs cannot be selected. The selected tab cannot be disabled, so one is always visible.
     */
    public Tabs enabled(int index, boolean enabled) {
        if (!enabled && index == selected.get()) {
            throw new IllegalStateException("Select another tab before disabling tab " + index);
        }
        tab(index).enabled = enabled;
        return this;
    }

    /**
     * Makes a button that selects a tab and shows whether it is selected.
     */
    public Button button(int index, Item active, Item inactive) {
        tab(index);
        Objects.requireNonNull(active, "active");
        Objects.requireNonNull(inactive, "inactive");
        return Button.of(() -> selected.get() == index ? active : inactive).onClick(player -> {
            if (tab(index).enabled) {
                select(index);
            }
        });
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public void build(Pane pane) {
        if (tabs.isEmpty()) {
            throw new IllegalStateException("Add at least one tab before placing the tabs");
        }
        area = pane;
        show(selected.get());
    }

    private void show(int index) {
        Tab chosen = tab(index);
        if (chosen.pane == null) {
            chosen.pane = area.pane(0, 0, width, height, chosen.content);
        }
        for (Tab tab : tabs) {
            if (tab.pane != null) {
                tab.pane.visible(tab == chosen);
            }
        }
    }

    private Tab tab(int index) {
        if (index < 0 || index >= tabs.size()) {
            throw new IndexOutOfBoundsException("There is no tab " + index + "; there are " + tabs.size());
        }
        return tabs.get(index);
    }

    private static final class Tab {

        private final Consumer<? super Pane> content;
        private Pane pane;
        private boolean enabled = true;

        private Tab(Consumer<? super Pane> content) {
            this.content = content;
        }
    }
}
