package com.itsmavey.GUIToolkit.Elements.Buttons;

import com.itsmavey.GUIToolkit.Elements.Elements.DummyElement;
import com.itsmavey.GUIToolkit.Elements.GuiElement;
import com.itsmavey.GUIToolkit.Elements.Icon;
import com.itsmavey.GUIToolkit.Pane.Pane;
import com.itsmavey.GUIToolkit.Pane.Types;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.function.BiConsumer;

public class StringButton extends GuiElement<String> {

    private String value;


    private void useGUI(Player player){


        Pane anvil = new Pane(Types.ANVIL);

        DummyElement input = new DummyElement(0,0,this.value, Material.PAPER, null);

        DummyElement result = new DummyElement(2, 0, "", Material.PAPER, (p, clickType) -> {
            ItemStack resultItem = p.getOpenInventory() != null ? p.getOpenInventory().getItem(2) : null;
            if (resultItem != null) {
                ItemMeta meta = resultItem.getItemMeta();
                if (meta != null && meta.hasDisplayName()) {
                    setValue(meta.getDisplayName());
                }
            }
            // close to avoid the client taking/replacing the result
            p.closeInventory();
        });

        anvil.addElement(input);
        anvil.addElement(result);


        anvil.show(player);
    }

    public StringButton(int x, int y, Icon icon, BiConsumer<Player, ClickType> action) {
        super(x, y, icon, action);

        this.value = "";
    }

    public StringButton(int x, int y, Icon icon, String value, BiConsumer<Player, ClickType> action) {
        super(x, y, icon, action);

        this.value = value;
    }

    @Override
    public void setValue(String value) {
        this.value = value;
    }

    @Override
    protected String getValue() {
        return this.value;
    }

    @Override
    public void onClick(Player player, ClickType clickType) {

        this.useGUI(player);

        super.onClick(player, clickType);
    }
}
