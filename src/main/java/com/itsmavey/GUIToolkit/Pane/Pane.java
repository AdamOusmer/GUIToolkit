package com.itsmavey.GUIToolkit.Pane;

import com.itsmavey.GUIToolkit.Elements.GuiElement;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;

import java.util.Objects;

public class Pane implements GuiPanes {

    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();

    private final Inventory inventory;
    private final Types type;

    private final String title;

    private final GuiElement[] elements;

    public Pane(Types type, String title) {
        this.type = type;
        this.title = title;

        if (type == Types.CHEST || type == Types.DOUBLE_CHEST) {

            this.inventory = org.bukkit.Bukkit.createInventory(this, type.getSize(), title);

        } else {
            this.inventory = org.bukkit.Bukkit.createInventory(this, type.toBukkitType(), title);
        }

        this.elements = new GuiElement[this.inventory.getSize() + 1];
    }

    public Pane(Types type, Component component) {
        this.type = Objects.requireNonNull(type);
        this.title = LEGACY_SERIALIZER.serialize(Objects.requireNonNull(component));

        if (type == Types.CHEST || type == Types.DOUBLE_CHEST) {

            this.inventory = org.bukkit.Bukkit.createInventory(this, type.getSize(), title);

        } else {
            this.inventory = org.bukkit.Bukkit.createInventory(this, type.toBukkitType(), title);
        }

        this.elements = new GuiElement[this.inventory.getSize() + 1];
    }

    public Pane(Types type) {
        this.type = type;
        this.title = type.name();

        if (type == Types.CHEST || type == Types.DOUBLE_CHEST) {

            this.inventory = org.bukkit.Bukkit.createInventory(this, type.getSize(), title);

        } else {
            this.inventory = org.bukkit.Bukkit.createInventory(this, type.toBukkitType(), title);
        }

        this.elements = new GuiElement[this.inventory.getSize() + 1];
    }

    public Pane(Types type, Inventory inventory) {
        this.type = Objects.requireNonNull(type);
        this.title = inventory.getTitle();
        this.inventory = inventory;
        this.elements = new GuiElement[this.inventory.getSize() + 1];
    }


    public void addElement(GuiElement element) {

        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }

        int slot = element.getSlot();

        if (slot < 0 || slot >= this.elements.length) {
            throw new IndexOutOfBoundsException("Element position is out of bounds for this pane.");
        }

        this.elements[slot] = element;

        this.refresh(slot);

    }

    @Override
    public void show(Player player) {

        if (player == null || !player.isOnline()) {
            throw new IllegalArgumentException("Player cannot be null or offline.");
        }

        player.openInventory(this.inventory);
    }

    private void refresh(int slot) {

        this.inventory.setItem(slot, this.elements[slot].render());

    }

    @Override
    public void refresh() {

        for (int i = 0; i < this.elements.length; i++) {
            if (this.elements[i] != null) {
                this.refresh(i);
            }
        }

        this.inventory.getViewers().forEach(viewer -> {
            if (viewer instanceof Player) {

                Player p = (Player) viewer;

                p.updateInventory();
            }

        });
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }

    @Override
    public Types getType() {
        return this.type;
    }

    @Override
    public void onclick(Player player, ClickType clickType, int slot) {

        if (slot < 0 || slot >= this.elements.length) {
            return;
        }

        GuiElement element = this.elements[slot];

        if (element != null) {
            element.onClick(player, clickType);
            this.refresh(slot);
            player.updateInventory();
        }

    }
}