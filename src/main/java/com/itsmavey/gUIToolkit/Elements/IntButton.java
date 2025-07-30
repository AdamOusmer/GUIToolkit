package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Objects;
import java.util.function.BiConsumer;

public class IntButton implements GuiElement {

    private int value;
    private final Icon icon;
    private final BiConsumer<Player, ClickType> Action;
    private final int minValue;
    private final int increment;
    private final boolean showAmount;


    public IntButton(Icon icon, BiConsumer<Player, ClickType> action, int minValue, int increment, boolean showAmount) {
        this.icon = Objects.requireNonNull(icon);
        this.Action = Objects.requireNonNull(action);
        this.minValue = minValue;
        this.increment = increment;
        this.value = 0;
        this.showAmount = showAmount;
    }

    public IntButton(Icon icon, int increment, BiConsumer<Player, ClickType> action, boolean showAmount) {
        this(icon, action, 0, increment, showAmount);
    }

    public IntButton(Icon icon, BiConsumer<Player, ClickType> action, int minValue, boolean showAmount) {
        this(icon, action, minValue, 1, showAmount);
    }

    public IntButton(Icon icon, BiConsumer<Player, ClickType> action, boolean showAmount) {
        this(icon, action, 0, 1, showAmount);
    }


    public IntButton(IntButton intButton) {
        this.icon = intButton.getIcon();
        this.Action = intButton.Action;
        this.minValue = intButton.minValue;
        this.value = intButton.value;
        this.increment = intButton.increment;
        this.showAmount = intButton.showAmount;
    }

    @Override
    public Icon getIcon() {
        return this.icon;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {

        this.Action.accept(player, clickType);

        if (clickType == ClickType.LEFT) {
            this.value += this.increment;
        } else if (clickType == ClickType.RIGHT) {
            this.value -= this.increment;
        }

        if (this.value < minValue) {
            this.value = minValue;
        }

        if (this.showAmount) {
            this.icon.setAmount(this.value);
        }
    }

    public int getValue() {
        return this.value;
    }

}
