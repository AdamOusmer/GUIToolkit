package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Pages;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.AsyncState;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class AsyncLoadingTopic {

    private AsyncLoadingTopic() {
    }

    static Menu menu() {
        return Menu.chest(2, "&6Async loading", view -> {
            AsyncState<List<String>> items = view.load(Collections.emptyList(), AsyncLoadingTopic::slowLookup);
            Pages<String> pages = view.pages(items, name -> Item.of(Material.PAPER, "&f" + name),
                    (player, name) -> player.sendMessage("Picked " + name));
            pages.loading(Item.of(Material.GLASS, "&7Loading..."));
        });
    }

    private static List<String> slowLookup() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return Arrays.asList("Alpha", "Beta", "Gamma", "Delta", "Epsilon");
    }
}
