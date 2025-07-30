package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;

public class ToggleVisual {

    private static final Icon defaultEnabledIcon = new Icon(
            "Enabled",
            List.of("This toggle is enabled"),
            new ItemStack(Material.INK_SACK, 1, (short) 2) // Green dye
    );

    private static final Icon defaultDisabledIcon = new Icon(
            "Disabled",
            List.of("This toggle is disabled"),
            new ItemStack(Material.INK_SACK, 1, (short) 5) // Purple dye for same shape
    );

    private final Icon enabledIcon;
    private final Icon disabledIcon;

    private final ToggleButton toggleButton;


    public ToggleVisual(Icon enabledIcon, Icon disabledIcon, ToggleButton toggleButton) {

        this.enabledIcon = Objects.requireNonNullElse(enabledIcon, defaultEnabledIcon);
        this.disabledIcon = Objects.requireNonNullElse(disabledIcon, defaultDisabledIcon);

        this.toggleButton = Objects.requireNonNull(toggleButton);
    }

    public ToggleVisual(ToggleVisual toggleVisual) {
        this.enabledIcon = toggleVisual.enabledIcon;
        this.disabledIcon = toggleVisual.disabledIcon;
        this.toggleButton = toggleVisual.toggleButton;
    }

    public Icon getEnabledIcon() {
        return enabledIcon;
    }

    public Icon getDisabledIcon() {
        return disabledIcon;
    }
}
