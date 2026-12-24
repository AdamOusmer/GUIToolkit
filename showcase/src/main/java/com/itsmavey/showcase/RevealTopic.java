package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Reveal;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Material;
import org.bukkit.Sound;

final class RevealTopic {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");

    private RevealTopic() {
    }

    static Menu menu() {
        return Menu.chest(1, "&6Reveal animations", view -> {
            view.button(0, 0, Item.of(Material.ARROW, "&eRows"), player -> view.open(revealing(Reveal.rows())));
            view.button(1, 0, Item.of(Material.ARROW, "&eColumns"), player -> view.open(revealing(Reveal.columns())));
            view.button(2, 0, Item.of(Material.ARROW, "&eCell by cell"), player -> view.open(revealing(Reveal.cellByCell())));
            view.button(3, 0, Item.of(Material.ARROW, "&eSnake"), player -> view.open(revealing(Reveal.snake())));
            view.button(4, 0, Item.of(Material.ARROW, "&eRandom"), player -> view.open(revealing(Reveal.random())));
        });
    }

    private static Menu revealing(Reveal reveal) {
        return Menu.chest(4, "&6Revealing...", view -> {
            view.fill(FRAME);
            view.back(4, 3);
            view.reveal(reveal.every(2).sound(Sound.CLICK));
        });
    }
}
