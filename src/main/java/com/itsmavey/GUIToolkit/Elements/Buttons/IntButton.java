package com.itsmavey.GUIToolkit.Elements.Buttons;

import com.itsmavey.GUIToolkit.Elements.GuiElement;
import com.itsmavey.GUIToolkit.Elements.Icon;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.List;
import java.util.function.BiConsumer;

public class IntButton extends GuiElement<Integer> {

    private int value;


    public IntButton(int x, int y, Icon icon, BiConsumer<Player, ClickType> action) {
        super(x, y, icon, action);

        this.value = icon.getAmount();

        List<String> lore = icon.getLore();

        lore.add(0, "§aValeur actuelle : §6" + String.valueOf(value));

        this.getIcon().setLore(lore);
    }

    @Override
    protected Integer getValue() {
        return value;
    }

    @Override
    public void setValue(Integer value) {

        this.value = value;

        List<String> lore = this.getIcon().getLore();

        if (!lore.isEmpty()) {
            lore.set(0, "§aValeur actuelle : §6" + value);
        }

        this.getIcon().setLore(lore);

        super.setAmount(value);
    }

    @Override
    public void onClick(Player player, ClickType clickType) {

        int value = this.value;

        if (clickType.isLeftClick()) {
            value++;
        } else if (clickType.isRightClick()) {
            value = Math.max(0, this.value - 1);
        }

        this.setValue(value);

        this.setAmount(value == 0 ? 1 : value);

        super.onClick(player, clickType);
    }
}
