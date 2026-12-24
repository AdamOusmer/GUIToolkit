package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.platform.WindowType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Rows of characters and the items they stand for. A space is an empty cell.
 */
final class Layout {

    private static final char EMPTY = ' ';

    private final List<String> rows;
    private final Map<Character, Part> parts;

    private Layout(List<String> rows, Map<Character, Part> parts) {
        this.rows = rows;
        this.parts = parts;
    }

    Layout(Settings settings) {
        this(settings.strings("layout"), readParts(settings));
        if (rows.isEmpty()) {
            throw settings.problem("layout", "needs at least one row");
        }
    }

    /**
     * The same rows, where the items of a menu replace those of its pattern.
     */
    Layout with(Settings menu) {
        Map<Character, Part> combined = new LinkedHashMap<>(parts);
        combined.putAll(readParts(menu));
        return new Layout(rows, combined);
    }

    void check(Settings settings, WindowType window) {
        String source = settings.has("pattern") ? "pattern" : "layout";
        settings.checked(source, () -> window.slots(rows.size()));
        for (String row : rows) {
            if (row.length() != window.columns()) {
                throw settings.problem(source, "a row needs " + window.columns() + " characters: \"" + row + "\"");
            }
        }
        String all = String.join("", rows);
        all.chars().filter(key -> key != EMPTY && !parts.containsKey((char) key)).findFirst().ifPresent(key -> {
            throw settings.problem("items", "nothing is defined for " + (char) key);
        });
        parts.keySet().stream().filter(key -> all.indexOf(key) < 0).findFirst().ifPresent(key -> {
            throw settings.problem("items", "the layout does not use " + key);
        });
    }

    int height() {
        return rows.size();
    }

    void place(MenuView view, Supplier<MenuContext> context) {
        view.layout(rows.toArray(new String[0]));
        parts.forEach((key, part) -> part.place(view, key, context));
    }

    private static Map<Character, Part> readParts(Settings settings) {
        Map<Character, Part> parts = new LinkedHashMap<>();
        if (settings.has("items")) {
            Settings section = settings.section("items");
            for (String key : section.keys()) {
                if (key.length() != 1 || key.charAt(0) == EMPTY) {
                    throw section.problem(key, "an item needs exactly one character");
                }
                parts.put(key.charAt(0), part(section.sections(key)));
            }
        }
        return parts;
    }

    private static Part part(List<Settings> sections) {
        if (sections.size() == 1 && sections.get(0).has("content")) {
            Content content = sections.get(0).entry("content").create(Extensions::contents, ContentType::create);
            return (view, key, context) -> content.place(context.get(), view, key);
        }
        List<ItemTemplate> alternatives = sections.stream().map(ItemTemplate::new).collect(Collectors.toList());
        return (view, key, context) -> view.bind(key, index -> new ConfiguredItem(alternatives, context));
    }

    @FunctionalInterface
    private interface Part {

        void place(MenuView view, char key, Supplier<MenuContext> context);
    }
}
