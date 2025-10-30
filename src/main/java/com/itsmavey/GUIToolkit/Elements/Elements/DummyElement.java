package com.itsmavey.GUIToolkit.Elements.Elements;

import com.itsmavey.GUIToolkit.Elements.GuiElement;
import com.itsmavey.GUIToolkit.Elements.Icon;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;

public class DummyElement extends GuiElement<Void> {


    private static Icon createIcon(String Title, Material material) {
        return new Icon(Title, new ItemStack(material));
    }


    public DummyElement(int x, int y, String Title, Material material, BiConsumer<Player, ClickType> action) {
        super(x, y, DummyElement.createIcon(Title, material), action);
    }


    @Override
    public void setValue(Void value) {

    }

    @Override
    public void onClick(Player player, ClickType clickType) {
        super.onClick(player, clickType);
    }

    @Override
    protected Void getValue() {
        return null;
    }
}
