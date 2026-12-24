package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.function.BiConsumer;

public final class Toggle extends Element {

    private final Item on;
    private final Item off;
    private final MutableState<Boolean> value;
    private BiConsumer<Player, Boolean> onChange = (player, on) -> { };
    private boolean locked;

    private Toggle(Item on, Item off, MutableState<Boolean> value) {
        this.on = Objects.requireNonNull(on, "on");
        this.off = Objects.requireNonNull(off, "off");
        this.value = Objects.requireNonNull(value, "value");
    }

    public static Toggle of(Item on, Item off) {
        return of(on, off, State.of(false));
    }

    public static Toggle of(Item on, Item off, MutableState<Boolean> value) {
        return new Toggle(on, off, value);
    }

    public Toggle onChange(BiConsumer<Player, Boolean> action) {
        onChange = Objects.requireNonNull(action, "action");
        return this;
    }

    public boolean value() {
        return value.get();
    }

    public Toggle value(boolean on) {
        value.set(on);
        return this;
    }

    /**
     * While locked, players cannot flip it but code still can.
     */
    public Toggle locked(boolean locked) {
        this.locked = locked;
        return this;
    }

    @Override
    protected Item render() {
        return value.get() ? on : off;
    }

    @Override
    protected void click(Player player, Click click) {
        if (!locked) {
            value.set(!value.get());
            onChange.accept(player, value.get());
        }
    }
}
