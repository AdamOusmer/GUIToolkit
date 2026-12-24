package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Window;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.TimeUnit;

/**
 * Remembers what a window shows, so that it survives closing, reopening and a change of title. Subclasses open the real
 * window and draw its slots.
 */
public abstract class ServerWindow implements Window {

    private static final int PLAYER_INVENTORY_SIZE = 36;

    private final Player viewer;
    private final WindowSpec spec;
    private final OpenWindows openWindows;
    private final Map<Integer, Integer> properties = new HashMap<>();
    private final ItemStack[] covered = new ItemStack[PLAYER_INVENTORY_SIZE];
    private String title;
    private Inventory cover;
    private long shownAt;

    protected ServerWindow(Player viewer, WindowSpec spec, OpenWindows openWindows) {
        this.viewer = Objects.requireNonNull(viewer, "viewer");
        this.spec = Objects.requireNonNull(spec, "spec");
        this.openWindows = Objects.requireNonNull(openWindows, "openWindows");
        this.title = spec.title();
    }

    /**
     * Opens the window with its slots already filled. Does nothing if another plugin refuses it.
     */
    protected abstract void show(String title);

    /**
     * Must copy the stack if it keeps it.
     */
    protected abstract void draw(int slot, ItemStack stack);

    /**
     * Takes over the open window of another view, which gets the closed one in return. Both keep showing their own slots.
     * Returns false when this kind of window cannot do that.
     */
    protected boolean swap(ServerWindow other) {
        return false;
    }

    /**
     * Sends what the client forgets, or replaces by a result of its own, when its window or slots change.
     */
    protected void resendDetails() {
        spec.type().clientResult().ifPresent(result -> openWindows.sendAgain(viewer, result));
        properties.forEach((id, value) -> openWindows.property(viewer, id, value));
    }

    @Override
    public final void open() {
        show(title);
        if (!isOpen()) {
            return;
        }
        if (spec.coversPlayerInventory()) {
            cover = openWindows.coverPlayerInventory(viewer, covered);
        }
        shown();
    }

    @Override
    public final boolean replace(Window open) {
        if (!(open instanceof ServerWindow) || !spec.hasShapeOf(((ServerWindow) open).spec) || !swap((ServerWindow) open)) {
            return false;
        }
        openWindows.replace(viewer, spec, title);
        if (spec.coversPlayerInventory()) {
            cover = openWindows.coverPlayerInventory(viewer, covered);
            ((ServerWindow) open).cover = null;
        }
        shown();
        return true;
    }

    @Override
    public final void slot(int slot, ItemStack stack) {
        if (slot < spec.size()) {
            draw(slot, stack);
        } else {
            cover(slot - spec.size(), stack);
        }
        if (isOpen() && openWindows.send(viewer, slot) && changesTheClientResult(slot)) {
            resendDetails();
        }
    }

    @Override
    public final void title(String title) {
        this.title = title;
        if (isOpen()) {
            openWindows.title(viewer, spec, title);
            shown();
        }
    }

    @Override
    public final void property(int id, int value) {
        properties.put(id, value);
        if (isOpen()) {
            openWindows.property(viewer, id, value);
        }
    }

    @Override
    public final void resend() {
        if (isOpen()) {
            viewer.updateInventory();
            resendDetails();
        }
    }

    @Override
    public final void closed() {
        boolean hidInventory = cover != null;
        cover = null;
        if (isOpen()) {
            openWindows.closeLate(viewer, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - shownAt));
            openWindows.showRealInventory(viewer);
        } else if (hidInventory && viewer.isOnline()) {
            viewer.updateInventory();
        }
    }

    protected final Player viewer() {
        return viewer;
    }

    private boolean changesTheClientResult(int slot) {
        OptionalInt result = spec.type().clientResult();
        return result.isPresent() && slot < spec.size() && slot != result.getAsInt();
    }

    private void shown() {
        shownAt = System.nanoTime();
        resendDetails();
    }

    private void cover(int own, ItemStack stack) {
        covered[own] = stack == null ? null : stack.clone();
        if (cover != null) {
            cover.setItem(own, stack);
        }
    }
}
