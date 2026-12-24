package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.SharedMenu;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.plugin.Plugin;

final class Hub {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");

    private Hub() {
    }

    static Menu menu(Plugin plugin, Menus menus) {
        SharedMenu vote = new SharedMenuTopic();
        Menu storage = StorageTopic.menu();
        Menu containers = ContainersTopic.menu();
        Menu configured = ConfigTopic.menu(plugin, menus);
        return Menu.chest(5, "&6GUIToolkit Showcase", view -> {
            view.border(FRAME);
            view.button(1, 1, Item.of(Material.ANVIL, "&eWidgets"), player -> view.open(WidgetsTopic.menu()));
            view.button(2, 1, Item.of(Material.BEACON, "&eLayouts and panes"), player -> view.open(LayoutsTopic.menu()));
            view.button(3, 1, Item.of(Material.EMERALD, "&eShared menu"), player -> view.open(vote.menu()));
            view.button(4, 1, Item.of(Material.CHEST, "&eStorage"), player -> view.open(storage));
            view.button(5, 1, Item.of(Material.HOPPER, "&eContainers"), player -> view.open(containers));
            view.button(6, 1, Item.of(Material.BOOK_AND_QUILL, "&ePrompts"), player -> view.open(PromptsTopic.menu()));
            view.button(1, 2, Item.of(Material.WATCH, "&eAsync loading"), player -> view.open(AsyncLoadingTopic.menu()));
            view.button(2, 2, Item.of(Material.FEATHER, "&ePlayer inventory canvas"), player -> view.open(PlayerInventoryTopic.menu()));
            view.button(3, 2, Item.of(Material.GLOWSTONE, "&eReveal animations"), player -> view.open(RevealTopic.menu()));
            view.button(4, 2, Item.of(Material.COMPASS, "&eTitle animation"), player -> view.open(TitleAnimationTopic.menu()));
            view.button(5, 2, Item.of(Material.PAPER, "&eConfigured (YAML) menu"), player -> view.open(configured));
            view.button(4, 3, Item.of(Material.BARRIER, "&cClose"), player -> view.close());
            view.onClose(player -> player.sendMessage(ChatColor.GOLD + "Showcase closed. Type " + ChatColor.YELLOW + "/showcase"
                    + ChatColor.GOLD + " to come back."));
        });
    }
}
