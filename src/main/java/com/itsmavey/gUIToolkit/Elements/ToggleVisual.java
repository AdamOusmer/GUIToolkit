package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class ToggleVisual {

    private static final Icon defaultEnabledIcon = new Icon(
            "Enabled",
            Arrays.asList("This toggle is enabled"), // Remplacement de List.of
            new ItemStack(Material.INK_SACK, 1, (short) 2) // Green dye
    );

    private static final Icon defaultDisabledIcon = new Icon(
            "Disabled",
            Arrays.asList("This toggle is disabled"), // Remplacement de List.of
            new ItemStack(Material.INK_SACK, 1, (short) 5) // Purple dye for same shape
    );

    private final Icon enabledIcon;
    private final Icon disabledIcon;

    private final int[] position = new int[2];

    private Icon currentIcon;

    public ToggleVisual(Icon enabledIcon, Icon disabledIcon, int x, int y, boolean initialState) {

        this.enabledIcon = enabledIcon != null ? enabledIcon : defaultEnabledIcon; // Remplacement de Objects.requireNonNullElse
        this.disabledIcon = disabledIcon != null ? disabledIcon : defaultDisabledIcon; // Remplacement de Objects.requireNonNullElse

        this.currentIcon = initialState ? enabledIcon : disabledIcon;

        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative");
        }

        this.position[0] = x;
        this.position[1] = y;
    }

    public ToggleVisual(ToggleVisual toggleVisual) {
        this.enabledIcon = toggleVisual.enabledIcon;
        this.disabledIcon = toggleVisual.disabledIcon;

        this.currentIcon = toggleVisual.currentIcon;
    }

    public void enable() {
        this.currentIcon = this.enabledIcon;
    }

    public void disable() {
        this.currentIcon = this.disabledIcon;
    }

    public Icon getIcon() {
        return this.currentIcon;
    }

    public int[] getPosition() {
        return new int[]{this.position[0], this.position[1]};
    }

}