package com.itsmavey.gUIToolkit.Elements;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.Objects;
import java.util.function.BiConsumer;

public class ToggleButton implements GuiElement {

    private final Icon icon;
    private final Icon offIcon;
    private final BiConsumer<Player, ClickType> action;
    private boolean toggled;

    public ToggleButton(Icon icon, BiConsumer<Player, ClickType> action, Icon offIcon, boolean initialState) {
        this.icon = Objects.requireNonNull(icon, "Icon cannot be null");
        this.action = Objects.requireNonNull(action, "Action cannot be null");
        this.offIcon = offIcon;
        this.toggled = initialState;
    }

    public ToggleButton(Icon icon, BiConsumer<Player, ClickType> action, Icon offIcon) {
        this(icon, action, offIcon, false);
    }

    public ToggleButton(Icon icon, BiConsumer<Player, ClickType> action) {
        this(icon, action, null, false);
    }

    public ToggleButton(ToggleButton toggleButton) {
        this.icon = toggleButton.getDefaultIcon();
        this.offIcon = toggleButton.getOffIcon();
        this.action = toggleButton.action;
        this.toggled = toggleButton.isToggled();
    }

    @Override
    public Icon getIcon() {

    if (this.offIcon == null) {
            return this.icon;
        }
        return this.toggled ? this.icon : this.offIcon;
    }

    public Icon getDefaultIcon() {
        return this.icon;
    }

    public Icon getOffIcon() {
        return this.offIcon;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {
        this.action.accept(player, clickType);

        this.toggled = !toggled; // Toggle the state
    }

    public boolean isToggled() {
        return this.toggled;
    }
}