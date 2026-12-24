package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * One item of a menu. Everything without placeholders is put on the item once, when the file is loaded.
 */
final class ItemTemplate {

    private static final int DEFAULT_REFRESH_TICKS = 20;
    private static final String ANY_CLICK = "any";
    private static final Map<ClickType, String> CLICK_KEYS = Arrays.stream(ClickType.values())
            .collect(Collectors.toMap(Function.identity(), type -> type.name().toLowerCase(Locale.ROOT).replace('_', '-')));

    private final Item item;
    private final List<Detail> live = new ArrayList<>();
    private final Requirement visible;
    private final int refreshTicks;
    private final Map<String, ClickHandler> clicks;

    ItemTemplate(Settings settings) {
        Item fixed = ItemFormat.read(settings);
        for (Detail detail : details(settings)) {
            if (detail.isFixed()) {
                Item previous = fixed;
                fixed = settings.checked(detail.key, () -> detail.addTo(previous, null));
            } else {
                live.add(detail);
            }
        }
        this.item = fixed;
        this.visible = Requirements.read(settings, "show");
        this.refreshTicks = settings.integer("refresh", live.isEmpty() ? 0 : DEFAULT_REFRESH_TICKS, 0, Integer.MAX_VALUE);
        this.clicks = settings.has("click") ? clicks(settings.section("click")) : Collections.emptyMap();
    }

    boolean isVisibleIn(MenuContext context) {
        return visible.test(context);
    }

    int refreshTicks() {
        return refreshTicks;
    }

    ClickType[] clickTypes() {
        return CLICK_KEYS.keySet().stream().filter(type -> clicks.containsKey(CLICK_KEYS.get(type))).toArray(ClickType[]::new);
    }

    Item item(MenuContext context) {
        Item drawn = item;
        for (Detail detail : live) {
            drawn = detail.addTo(drawn, context);
        }
        return drawn;
    }

    boolean reactsTo(ClickType type) {
        return handler(type) != null;
    }

    void click(MenuContext context, ClickType type) {
        handler(type).run(context);
    }

    private ClickHandler handler(ClickType type) {
        return clicks.getOrDefault(CLICK_KEYS.get(type), clicks.get(ANY_CLICK));
    }

    private static Map<String, ClickHandler> clicks(Settings settings) {
        return Stream.concat(Stream.of(ANY_CLICK), CLICK_KEYS.values().stream())
                .filter(settings::has)
                .collect(Collectors.toMap(Function.identity(), key -> new ClickHandler(settings, key)));
    }

    private static List<Detail> details(Settings settings) {
        List<Detail> details = new ArrayList<>();
        if (settings.has("name")) {
            details.add(new Detail("name", Collections.singletonList(settings.text("name")), (item, texts) -> item.name(texts.get(0))));
        }
        if (settings.has("lore")) {
            details.add(new Detail("lore", settings.texts("lore"), Item::lore));
        }
        if (settings.has("skull")) {
            details.add(new Detail("skull", Collections.singletonList(settings.plainText("skull")),
                    (item, texts) -> item.skull(skull(texts.get(0)))));
        }
        return details;
    }

    private static Skull skull(String text) {
        return Skull.parse(text).orElseThrow(() -> new IllegalArgumentException("Not a player or a head texture: " + text));
    }

    private static final class Detail {

        private final String key;
        private final List<Text> texts;
        private final BiFunction<Item, List<String>, Item> change;

        private Detail(String key, List<Text> texts, BiFunction<Item, List<String>, Item> change) {
            this.key = key;
            this.texts = texts;
            this.change = change;
        }

        private boolean isFixed() {
            return texts.stream().allMatch(Text::isFixed);
        }

        private Item addTo(Item item, MenuContext context) {
            return change.apply(item, texts.stream().map(text -> text.in(context)).collect(Collectors.toList()));
        }
    }
}
