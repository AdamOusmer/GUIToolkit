package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Pane;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Material;

final class PlayerInventoryTopic {

    private PlayerInventoryTopic() {
    }

    static Menu menu() {
        return Menu.chest(1, "&6Canvas", view -> {
            view.item(4, 0, Item.of(Material.PAPER, "&fYour own inventory below is the canvas"));

            Pane canvas = view.playerInventory();
            canvas.item(2, 0, Item.of(Material.WOOL, 15, " "));
            canvas.item(6, 0, Item.of(Material.WOOL, 15, " "));
            canvas.row(3, Item.of(Material.WOOL, 1, " "));
            canvas.fill(Item.of(Material.STAINED_GLASS_PANE, 0, " "));
        }).coverPlayerInventory();
    }
}
