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
    private final int decrementValue;


    public IntButton(Icon icon, BiConsumer<Player, ClickType> action, int minValue, int decrementValue) {
        this.icon = Objects.requireNonNull(icon);
        this.Action = Objects.requireNonNull(action);
        this.minValue = minValue;
        this.decrementValue = decrementValue;
        this.value = 0;
    }

    public IntButton(Icon icon, int decrementValue, BiConsumer<Player, ClickType> action) {
        this(icon, action, 0, decrementValue);
    }

    public IntButton(Icon icon, BiConsumer<Player, ClickType> action, int minValue) {
        this(icon, action, minValue, 1);
    }

    public IntButton(Icon icon, BiConsumer<Player, ClickType> action) {
        this(icon, action, 0, 1);
    }


    public IntButton(IntButton intButton) {
        this.icon = intButton.getIcon();
        this.Action = intButton.Action;
        this.minValue = intButton.minValue;
        this.value = intButton.value;
        this.decrementValue = intButton.decrementValue;
    }

    @Override
    public Icon getIcon() {
        return this.icon;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {

        this.Action.accept(player, clickType);

        if (clickType == ClickType.LEFT) {
            this.value++;
        } else if (clickType == ClickType.RIGHT) {
            this.value--;
        }

        if (this.value < minValue) {
            this.value = minValue;
        }
    }

    public int getValue() {
        return this.value;
    }

}
