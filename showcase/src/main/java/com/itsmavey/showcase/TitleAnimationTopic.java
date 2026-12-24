package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Material;

final class TitleAnimationTopic {

    private static final String[] FRAMES = {"&c>", "&6>>", "&e>>>", "&a>>>>", "&b>>>>>"};

    private TitleAnimationTopic() {
    }

    static Menu menu() {
        return Menu.chest(1, "&6Title animation", view -> {
            view.item(4, 0, Item.of(Material.COMPASS, "&fWatch the title bar"));
            int[] frame = {0};
            view.every(5, () -> {
                frame[0] = (frame[0] + 1) % FRAMES.length;
                view.title("&6Title animation " + FRAMES[frame[0]]);
            });
        });
    }
}
