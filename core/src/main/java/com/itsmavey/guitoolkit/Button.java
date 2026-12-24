package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class Button extends Element {

    private final Supplier<Item> item;
    private BiConsumer<Player, Click> onClick;
    private Item busyItem;
    private boolean concurrent;
    private int running;
    private int refreshTicks;
    private Supplier<?> renderKey = () -> null;
    private boolean refreshesMenu;

    private Button(Supplier<Item> item) {
        this.item = item;
    }

    public static Button of(Item item) {
        Objects.requireNonNull(item, "item");
        return new Button(() -> item);
    }

    public static Button of(Supplier<Item> item) {
        return new Button(Objects.requireNonNull(item, "item"));
    }

    public Button onClick(Consumer<Player> action) {
        Objects.requireNonNull(action, "action");
        return onClick((player, click) -> action.accept(player));
    }

    public Button onClick(BiConsumer<Player, Click> action) {
        onClick = Objects.requireNonNull(action, "action");
        return this;
    }

    /**
     * Runs work that finishes later. Clicks are ignored, and the busy item is shown if there is one, until it does.
     */
    public Button onClickAsync(Item busyItem, Function<Player, ? extends CompletableFuture<?>> work) {
        Objects.requireNonNull(work, "work");
        this.busyItem = busyItem;
        return onClick((player, click) -> {
            if (concurrent || !isBusy()) {
                run(player, work);
            }
        });
    }

    /**
     * Lets a click start more work of {@link #onClickAsync} while earlier work is still running.
     */
    public Button concurrent() {
        concurrent = true;
        return this;
    }

    /**
     * Refreshes the whole menu after each click.
     */
    public Button refreshMenuOnClick() {
        refreshesMenu = true;
        return this;
    }

    /**
     * Asks for the item again only when this key has changed. Use it for items that are expensive to build.
     */
    public Button renderKey(Supplier<?> key) {
        renderKey = Objects.requireNonNull(key, "key");
        return this;
    }

    public Button accept(ClickType... types) {
        allow(types);
        return this;
    }

    public Button ignore(ClickType... types) {
        deny(types);
        return this;
    }

    /**
     * Redraws this button at its own pace, for items that depend on something other than a state.
     */
    public Button refreshEvery(int ticks) {
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be at least 1, got " + ticks);
        }
        refreshTicks = ticks;
        if (isPlaced()) {
            placed();
        }
        return this;
    }

    @Override
    protected void placed() {
        if (refreshTicks > 0) {
            redrawEvery(refreshTicks);
        }
    }

    @Override
    protected Object renderKey() {
        Object key = renderKey.get();
        return key == null ? null : Arrays.asList(key, isBusy());
    }

    @Override
    protected Item render() {
        return isBusy() && busyItem != null ? busyItem : item.get();
    }

    @Override
    protected boolean reactsTo(Click click) {
        return (onClick != null || refreshesMenu) && super.reactsTo(click);
    }

    @Override
    protected void click(Player player, Click click) {
        MenuView menu = view();
        if (onClick != null) {
            onClick.accept(player, click);
        }
        if (refreshesMenu) {
            menu.refresh();
        }
    }

    private void run(Player player, Function<Player, ? extends CompletableFuture<?>> work) {
        MenuView menu = view();
        running(1);
        try {
            work.apply(player).whenComplete((result, failure) -> menu.onMainThread(() -> {
                running(-1);
                if (failure != null) {
                    menu.menus().report("finish a click in " + menu, failure);
                }
            }));
        } catch (RuntimeException | LinkageError e) {
            running(-1);
            throw e;
        }
    }

    private boolean isBusy() {
        return running > 0;
    }

    private void running(int change) {
        running += change;
        redraw();
    }
}
