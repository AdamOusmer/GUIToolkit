package com.itsmavey.guitoolkit;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Decides what a click or drag in one view does. A failing handler is logged and the ones after it still run.
 */
final class ClickRouter {

    private static final long NANOS_PER_TICK = 50_000_000L;

    private final MenuView view;
    private final ItemMover mover;
    private final Rules<ClickType> types = new Rules<>(ClickType.class);
    private final Rules<InventoryAction> actions = new Rules<>(InventoryAction.class);
    private final List<BiConsumer<Player, Click>> anywhere = new ArrayList<>();
    private final List<BiConsumer<Player, Click>> menu = new ArrayList<>();
    private final List<BiConsumer<Player, Click>> playerInventory = new ArrayList<>();
    private final List<Consumer<Player>> outside = new ArrayList<>();
    private final List<BiConsumer<Player, Drag>> drags = new ArrayList<>();
    private boolean playerInventoryUnlocked;
    private long cooldownNanos;
    private long readyAt;

    ClickRouter(MenuView view) {
        this.view = view;
        this.mover = new ItemMover(view);
    }

    /**
     * Returns true when the server must cancel the click.
     */
    boolean click(Click click) {
        if (view.ignoresInput() || !view.menus().allows(view, click)) {
            return true;
        }
        if (click.isOutside()) {
            outside.forEach(handler -> guarded(() -> handler.accept(click.player())));
            return false;
        }
        tell(anywhere, click);
        if (view.ignoresInput()) {
            return true;
        }
        if (view.isPlayerSlot(click.slot())) {
            return clickPlayerInventory(click);
        }
        tell(menu, click);
        if (view.ignoresInput()) {
            return true;
        }
        tell(view.paneHandlersAt(click.slot()), click);
        Element element = view.visibleAt(click.slot());
        if (!view.ignoresInput() && element != null && element.reactsTo(click) && tryStartCooldown()) {
            guarded(() -> element.clicked(click));
        }
        return true;
    }

    /**
     * Returns true when the server must cancel the drag. The server restores the cursor after a cancelled drag, so items
     * may only move once the event is over.
     */
    boolean drag(Set<Integer> slots, DragType type) {
        if (view.ignoresInput()) {
            return true;
        }
        report(slots, type);
        if (playerInventoryUnlocked && slots.stream().allMatch(view::isPlayerSlot)) {
            return false;
        }
        view.menus().scheduler().soon(() -> {
            if (view.isOpen()) {
                move(slots, type);
                view.flush();
            }
        });
        return true;
    }

    Optional<Boolean> rule(ClickType type) {
        return types.find(type);
    }

    boolean allows(InventoryAction action) {
        return actions.find(action).orElse(true);
    }

    ItemMover mover() {
        return mover;
    }

    void rule(boolean allowed, ClickType... types) {
        this.types.set(allowed, types);
    }

    void rule(boolean allowed, InventoryAction... actions) {
        this.actions.set(allowed, actions);
    }

    void onAnywhere(BiConsumer<Player, Click> handler) {
        anywhere.add(handler);
    }

    void onMenu(BiConsumer<Player, Click> handler) {
        menu.add(handler);
    }

    void onPlayerInventory(BiConsumer<Player, Click> handler) {
        playerInventory.add(handler);
    }

    void onOutside(Consumer<Player> handler) {
        outside.add(handler);
    }

    void onDrag(BiConsumer<Player, Drag> handler) {
        drags.add(handler);
    }

    void unlockPlayerInventory() {
        playerInventoryUnlocked = true;
    }

    void cooldown(int ticks) {
        if (ticks < 0) {
            throw new IllegalArgumentException("cooldown cannot be negative, got " + ticks);
        }
        cooldownNanos = ticks * NANOS_PER_TICK;
        readyAt = System.nanoTime();
    }

    private boolean clickPlayerInventory(Click click) {
        tell(playerInventory, click);
        if (view.ignoresInput() || !playerInventoryUnlocked || !allows(click.action())) {
            return true;
        }
        switch (click.type()) {
            case SHIFT_LEFT:
            case SHIFT_RIGHT:
                guarded(() -> mover.storeFrom(click.slot() - view.windowSize()));
                return true;
            case DOUBLE_CLICK:
                guarded(mover::collect);
                return true;
            default:
                return false;
        }
    }

    private void move(Set<Integer> slots, DragType type) {
        if (slots.size() == 1) {
            boolean single = type == DragType.SINGLE;
            click(new Click(view, slots.iterator().next(), single ? ClickType.RIGHT : ClickType.LEFT,
                    single ? InventoryAction.PLACE_ONE : InventoryAction.PLACE_ALL, -1));
        } else if (playerInventoryUnlocked) {
            guarded(() -> mover.spread(slots, type));
        }
    }

    private void report(Set<Integer> slots, DragType type) {
        if (drags.isEmpty()) {
            return;
        }
        for (boolean inPlayerInventory : new boolean[]{false, true}) {
            Set<Integer> side = new TreeSet<>(slots);
            side.removeIf(slot -> view.isPlayerSlot(slot) != inPlayerInventory);
            if (!side.isEmpty()) {
                Drag drag = new Drag(view, side, type, inPlayerInventory);
                drags.forEach(handler -> guarded(() -> handler.accept(view.viewer(), drag)));
            }
        }
    }

    private void tell(List<BiConsumer<Player, Click>> handlers, Click click) {
        handlers.forEach(handler -> guarded(() -> handler.accept(click.player(), click)));
    }

    private boolean tryStartCooldown() {
        if (cooldownNanos == 0) {
            return true;
        }
        long now = System.nanoTime();
        if (now - readyAt < 0) {
            return false;
        }
        readyAt = now + cooldownNanos;
        return true;
    }

    private void guarded(Runnable handler) {
        view.menus().guard("handle a click or drag in " + view, handler);
    }
}
