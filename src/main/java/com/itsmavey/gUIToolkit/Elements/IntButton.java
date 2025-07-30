package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Objects;
import java.util.function.BiConsumer;

public class IntButton implements GuiElement {

    private int value;
    private final Icon icon;
    private final BiConsumer<Player, ClickType> Action;

    private final int[] position = new int[2];

    private final int minValue;
    private final int increment;
    private final boolean showAmount;


    public IntButton(Icon icon, int x, int y, int increment, boolean showAmount, int minValue, BiConsumer<Player, ClickType> action) {
        this.icon = Objects.requireNonNull(icon);
        this.Action = action;
        this.minValue = minValue;
        this.increment = increment;
        this.value = 0;
        this.showAmount = showAmount;

        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative");
        }

        this.position[0] = x;
        this.position[1] = y;

    }

    public IntButton(Icon icon, int x, int y, int increment, boolean showAmount, BiConsumer<Player, ClickType> action) {
        this(icon, x, y, increment, showAmount, 0, action);
    }

    public IntButton(Icon icon, int x, int y, boolean showAmount, int minValue, BiConsumer<Player, ClickType> action) {
        this(icon, x, y, 1, showAmount, minValue, action);
    }

    public IntButton(Icon icon, int x, int y, boolean showAmount, BiConsumer<Player, ClickType> action) {
        this(icon, x, y, 0, showAmount, 1, action);
    }


    public IntButton(IntButton intButton) {
        this.icon = intButton.getIcon();
        this.Action = intButton.Action;
        this.minValue = intButton.minValue;
        this.value = intButton.value;
        this.increment = intButton.increment;
        this.showAmount = intButton.showAmount;

        // Copy position
        this.position[0] = intButton.position[0];
        this.position[1] = intButton.position[1];
    }

    @Override
    public Icon getIcon() {
        return this.icon;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {

        if (this.Action != null) {
            this.Action.accept(player, clickType);
        }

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

    public int[] getPosition() {
        return new int[]{this.position[0], this.position[1]};
    }

}
