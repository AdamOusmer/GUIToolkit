package com.itsmavey.GUIToolkit.Elements.Buttons;

import com.itsmavey.GUIToolkit.Elements.GuiElement;
import com.itsmavey.GUIToolkit.Elements.Icon;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.List;
import java.util.function.BiConsumer;

public class Button extends GuiElement<Boolean> {

    private boolean value;
    private Icon alternateIcon;
    private int alternateAmount = 1;


    public Button (int x, int y, Icon icon, BiConsumer<Player, ClickType> action) {
        super(x, y, icon, action);
        this.value = false;
        this.alternateIcon = icon;
        this.alternateAmount = icon.getAmount();
    }

    public Button(int x, int y, Icon icon, Icon alternateIcon, BiConsumer<Player, ClickType> action) {
        super(x, y, icon, action);
        this.value = false;
        this.alternateIcon = alternateIcon;

        if (alternateIcon == null) {
            this.alternateIcon = icon;
        }

        this.alternateAmount = 1;
    }

    @Override
    protected Boolean getValue() {
        return value;
    }

    @Override
    public void setValue(Boolean value) {
        this.value = value;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {
        this.value = !this.value;

        Icon alternateIcon = super.getIcon();
        super.setIcon(this.alternateIcon);

        this.setAlternateIcon(alternateIcon);

        super.onClick(player, clickType);
    }

    public Icon getAlternateIcon() {
        return alternateIcon;
    }

    public void setAlternateIcon(Icon alternateIcon) {

        if (alternateIcon == null) {
            throw new NullPointerException("alternateIcon can not be null");
        }

        this.alternateIcon = alternateIcon;
        this.alternateAmount = alternateIcon.getAmount();
    }

    public void setLoreAlternate(String... loreAlternate) {
        this.alternateIcon.setLore(loreAlternate);
    }

    public void setLoreAlternate(List<String> loreAlternate) {
        this.alternateIcon.setLore(loreAlternate);
    }

    public void setTitleAlternate(String titleAlternate) {
        this.alternateIcon.setTitle(titleAlternate);
    }

    public void setTitleAlternate(Component titleAlternate) {
        this.alternateIcon.setTitle(titleAlternate);
    }

    public void setAlternateAmount(int alternateAmount) {
        if (alternateAmount < 1) {
            throw new IllegalArgumentException("Button alternate amount can not be inferior of 1.");
        }
        this.alternateIcon.setAmount(alternateAmount);
        this.alternateAmount = alternateAmount;
    }
}
