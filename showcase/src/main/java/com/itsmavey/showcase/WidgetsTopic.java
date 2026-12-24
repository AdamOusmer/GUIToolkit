package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Label;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.ProgressBar;
import com.itsmavey.guitoolkit.Slider;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;

final class WidgetsTopic {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");
    private static final List<String> SEASONS = Arrays.asList("Spring", "Summer", "Autumn", "Winter");

    private WidgetsTopic() {
    }

    static Menu menu() {
        return Menu.chest(6, "&6Widgets", view -> {
            view.place(1, 0, Label.of("WIDGETS", WidgetsTopic::letter));
            view.border(FRAME);

            view.button(1, 1, Item.of(Material.STONE, "&eButton"), player -> player.sendMessage("Clicked the button"));
            view.toggle(2, 1, Item.of(Material.LEVER, "&aToggle: on"), Item.of(Material.LEVER, "&cToggle: off"),
                    (player, on) -> player.sendMessage("Toggle is now " + on));
            view.cycle(3, 1, SEASONS, season -> Item.of(Material.WOOL, "&f" + season),
                    (player, season) -> player.sendMessage("Season: " + season));
            view.counter(4, 1, Item.of(Material.GOLD_NUGGET, "&6Counter"), 0,
                    (player, number) -> player.sendMessage("Counter: " + number)).range(0, 10);
            view.input(5, 1, Item.of(Material.NAME_TAG, "&bText input"), "",
                    (player, text) -> player.sendMessage("Typed: " + text));

            MutableState<Double> value = State.of(0.5);
            Slider slider = Slider.horizontal(5, Item.of(Material.WOOL, 5, "&aSlider"), Item.of(Material.WOOL, 14, "&7Slider"))
                    .bind(value)
                    .onChange((player, number) -> player.sendMessage("Slider: " + number));
            view.place(1, 3, slider);
            view.place(1, 4, ProgressBar.horizontal(5,
                    Item.of(Material.WOOL, 5, "&aFilled"), Item.of(Material.WOOL, 14, "&7Empty"), value));
        });
    }

    private static Item letter(char letter) {
        return letter == ' ' ? null : Item.of(Material.PAPER, "&f" + letter);
    }
}
