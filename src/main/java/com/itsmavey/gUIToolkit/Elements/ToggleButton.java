package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Objects;
import java.util.function.BiConsumer;

public class ToggleButton implements GuiElement {

    private final Icon icon;
    private final BiConsumer<Player, ClickType> action;
    private boolean toggled;

    private final int[] position = new int[2];

    private final ToggleVisual visual;

    public ToggleButton(Icon icon, int x, int y, ToggleVisual visual , boolean initialState, BiConsumer<Player, ClickType> action) {
        this.icon = Objects.requireNonNull(icon, "Icon cannot be null");
        this.action = Objects.requireNonNull(action, "Action cannot be null");
        this.visual = visual;

        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative");
        }

        this.position[0] = x;
        this.position[1] = y;

        this.toggled = initialState;
    }

    public ToggleButton(Icon icon, int x, int y, ToggleVisual visual, BiConsumer<Player, ClickType> action) {
        this(icon, x, y, visual, false, action);
    }

    public ToggleButton(Icon icon, int x, int y, BiConsumer<Player, ClickType> action) {
        this(icon, x, y,  null , false, action);
    }

    public ToggleButton(ToggleButton toggleButton) {
        this.icon = toggleButton.getIcon();
        this.action = toggleButton.action;
        this.toggled = toggleButton.toggled;
        this.visual = toggleButton.visual;

        // Copy position
        this.position[0] = toggleButton.position[0];
        this.position[1] = toggleButton.position[1];
    }

    @Override
    public Icon getIcon() {
        return this.icon;
    }

    public Icon getDefaultIcon() {
        return this.icon;
    }

    public ToggleVisual getVisual() {
        return this.visual;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {
        this.action.accept(player, clickType);

        this.toggled = !toggled;

        if (this.visual != null) {
            if (this.toggled) {
                this.visual.enable();
            } else {
                this.visual.disable();
            }
        }
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public int[] getPosition() {
        return new int[]{this.position[0], this.position[1]};
    }
}