package com.itsmavey.GUIToolkit.Elements;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;


public abstract class GuiElement<T> {

    private final BiConsumer<Player, ClickType> action;
    private int x;
    private int y;
    private int slot;
    private int amount = 1;

    private Icon icon;

    private int slot(int x, int y) {
        return (y * 9) + x;
    }

    public GuiElement(int x, int y, Icon icon, BiConsumer<Player, ClickType> action) {
        if (icon == null) {
            throw new IllegalArgumentException("Icon can not be null.");
        }

        if (x < 0 || x > 8) {
            throw new IllegalArgumentException("X must be between 0 and 8");
        }

        if (y < 0) {
            throw new IllegalArgumentException("Y must be 0 or greater");
        }

        this.action = action;
        this.x = x;
        this.y = y;

        this.icon = icon;
        this.amount = icon.getAmount();

        this.slot = slot(x, y);
    }

    public abstract void setValue(T value);

    public void onClick(Player player, ClickType clickType) {
        if (this.action != null) {
            action.accept(player, clickType);
        }
    }

    public ItemStack render(){
        return this.icon.getItemStack();
    }

    public void setLore(List<String> lore) {
        this.icon.setLore(lore);
    }

    public void setLore(String... lore) {
        this.setLore(Arrays.asList(lore));
    }

    public void setTitle(String title) {
        this.icon.setTitle(title);
    }

    public void setTitle(Component title) {
        this.icon.setTitle(title);
    }

    public String getTitle() {
        return this.icon.getTitle();
    }

    public int getAmount() {
        return this.amount;
    }

    public void setAmount(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Button amount can not be inferior of 1.");
        }
        this.icon.setAmount(amount);
        this.amount = amount;
    }

    protected abstract T getValue();

    public int getSlot(){
        return this.slot;
    }

    protected int getX() {
        return x;
    }

    protected int getY() {
        return y;
    }

    public void setX(int x) {
        if (x < 0 || x > 8) {
            throw new IllegalArgumentException("X must be between 0 and 8");
        }

        this.x = x;
        this.slot = slot(x, this.y);
    }

    public void setY(int y) {
        if (y < 0) {
            throw new IllegalArgumentException("Y must be 0 or greater");
        }

        this.y = y;
        this.slot = slot(this.x, y);
    }

    protected void setIcon(Icon icon) {
        if (icon == null) {
            throw new IllegalArgumentException("Icon can not be null.");
        }

        this.icon = icon;
        this.amount = icon.getAmount();
    }

    protected Icon getIcon() {
        return this.icon;
    }

}
