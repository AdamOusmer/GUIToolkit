package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Direction;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Pane;
import com.itsmavey.guitoolkit.Scroll;
import com.itsmavey.guitoolkit.Tabs;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;

final class LayoutsTopic {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");
    private static final List<String> GEMS = Arrays.asList(
            "Diamond", "Emerald", "Gold", "Iron", "Coal", "Redstone", "Lapis", "Quartz");

    private LayoutsTopic() {
    }

    static Menu menu() {
        return Menu.chest(6, "&6Layouts and panes", view -> {
            Tabs tabs = Tabs.of(9, 4);
            tabs.add(LayoutsTopic::nestedPanes);
            tabs.add(LayoutsTopic::rotate);
            tabs.add(LayoutsTopic::flow);
            tabs.add(LayoutsTopic::scroll);
            view.place(0, 0, tabs);

            view.place(1, 4, tabs.button(0, Item.of(Material.CHEST, "&aNested panes"), Item.of(Material.CHEST, "&7Nested panes")));
            view.place(3, 4, tabs.button(1, Item.of(Material.COMPASS, "&aRotate"), Item.of(Material.COMPASS, "&7Rotate")));
            view.place(5, 4, tabs.button(2, Item.of(Material.FEATHER, "&aFlow"), Item.of(Material.FEATHER, "&7Flow")));
            view.place(7, 4, tabs.button(3, Item.of(Material.ARROW, "&aScroll"), Item.of(Material.ARROW, "&7Scroll")));
            view.back(4, 5);
        });
    }

    private static void nestedPanes(Pane pane) {
        pane.fill(Item.of(Material.GLASS, " "));
        pane.pane(2, 1, 5, 2, inner -> {
            inner.border(Item.of(Material.IRON_DOOR, " "));
            inner.item(2, 0, Item.of(Material.DIAMOND, "&bInside a nested pane"));
        });
    }

    private static void rotate(Pane pane) {
        Pane square = pane.pane(0, 0, 4, 4);
        square.item(0, 0, Item.of(Material.ARROW, "&f1"));
        square.item(1, 0, Item.of(Material.ARROW, "&f2"));
        square.item(2, 0, Item.of(Material.ARROW, "&f3"));
        square.item(3, 0, Item.of(Material.ARROW, "&f4"));
        pane.button(5, 1, Item.of(Material.COMPASS, "&eRotate 90 degrees"), player -> square.rotate(90));
    }

    private static void flow(Pane pane) {
        pane.flow(Direction.HORIZONTAL).gap(1).centered().items(
                Item.of(Material.WOOL, 1, "&91"), Item.of(Material.WOOL, 5, "&a2"), Item.of(Material.WOOL, 14, "&c3"));
    }

    private static void scroll(Pane pane) {
        pane.layout(
                "...ffffff",
                "ufffffdff",
                "fffffffff",
                "fffffffff");
        pane.bind('f', FRAME);
        Scroll<String> list = pane.scroll('.', GEMS, gem -> Item.of(Material.EMERALD, "&b" + gem),
                (player, gem) -> player.sendMessage("Picked " + gem));
        pane.bind('u', Item.of(Material.ARROW, "&aScroll up"), player -> list.up());
        pane.bind('d', Item.of(Material.ARROW, "&aScroll down"), player -> list.down());
    }
}
