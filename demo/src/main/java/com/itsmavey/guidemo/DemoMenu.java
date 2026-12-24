package com.itsmavey.guidemo;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Pages;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

final class DemoMenu {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");

    static final Menu SUBMENU = Menu.chest(1, "&6Submenu", view -> {
        view.item(4, 0, Item.of(Material.NAME_TAG, "&bOpened from the main menu"));
        view.back(8, 0);
    });

    static final Menu MAIN = Menu.chest(4, "&6GUIToolkit demo", view -> {
        view.layout(
                "fffffffff",
                "fbtci...f",
                "f.......f",
                "ff<s>ffff");
        view.bind('f', FRAME);

        view.button(1, 1, Item.of(Material.STONE, "&eButton"), player -> player.sendMessage("Clicked the button"));

        view.toggle(2, 1, Item.of(Material.INK_SACK, 10, "&aNotifications: on"),
                Item.of(Material.INK_SACK, 8, "&cNotifications: off"),
                (player, on) -> player.sendMessage("Notifications " + (on ? "on" : "off")));

        view.counter(3, 1, Item.of(Material.GOLD_NUGGET, "&6Amount"), 1,
                (player, amount) -> player.sendMessage("Amount: " + amount)).range(1, 64);

        view.input(4, 1, Item.of(Material.NAME_TAG, "&bNickname"), view.viewer().getName(),
                (player, text) -> player.sendMessage("Nickname: " + text));

        Pages<String> pages = view.pages('.', letters(),
                letter -> Item.of(Material.PAPER, "&f" + letter),
                (player, letter) -> player.sendMessage("Picked the letter " + letter));
        pages.previous(2, 3, Item.of(Material.ARROW, "&aPrevious page"));
        pages.next(4, 3, Item.of(Material.ARROW, "&aNext page"));

        view.button(3, 3, Item.of(Material.CHEST, "&dSubmenu"), player -> view.open(SUBMENU));
    });

    private static List<String> letters() {
        List<String> letters = new ArrayList<>(26);
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            letters.add(String.valueOf(letter));
        }
        return letters;
    }
}
