package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.platform.WindowType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

final class MenuDefinition {

    private static final int DEFAULT_REFRESH_TICKS = 100;

    private final WindowType window;
    private final Layout layout;
    private final Text title;
    private final Map<String, Argument> arguments = new LinkedHashMap<>();
    private final Requirement access;
    private final int refreshTicks;
    private final int cooldownTicks;
    private final ActionList whenOpened;
    private final ActionList whenClosed;
    private final Consumer<Menu> field;

    MenuDefinition(Settings settings, Map<String, Layout> patterns) {
        this.window = window(settings);
        this.layout = layout(settings, patterns);
        layout.check(settings, window);
        this.title = settings.text("title");
        for (Settings argument : settings.sections("arguments")) {
            if (arguments.put(argument.string("name"), argument.create(Extensions::arguments, ArgumentType::create)) != null) {
                throw argument.problem("name", "another argument has the same name");
            }
        }
        this.access = Requirements.read(settings, "requires");
        this.refreshTicks = settings.integer("refresh", DEFAULT_REFRESH_TICKS, 0, Integer.MAX_VALUE);
        this.cooldownTicks = settings.integer("click-cooldown", 0, 0, Integer.MAX_VALUE);
        this.whenOpened = new ActionList(settings, "open");
        this.whenClosed = new ActionList(settings, "close");
        this.field = settings.has("field") ? field(settings) : null;
    }

    void keepInField(ConfiguredMenus configured) {
        if (field != null) {
            field.accept(menu(configured));
        }
    }

    Menu menu(ConfiguredMenus configured, String... typed) {
        Map<String, Object> values = parse(typed);
        String initialTitle = title.isFixed() ? title.in(null) : "";
        return Menu.of(window, layout.height(), initialTitle, view -> layOut(view, configured, values))
                .onlyFor(player -> access.test(new MenuContext(configured, player, null, values)));
    }

    List<String> suggestions(int argument) {
        List<Argument> declared = new ArrayList<>(arguments.values());
        return argument < declared.size() ? declared.get(argument).suggestions() : Collections.emptyList();
    }

    private void layOut(MenuView view, ConfiguredMenus configured, Map<String, Object> values) {
        if (!title.isFixed()) {
            view.title(title.in(new MenuContext(configured, view.viewer(), view, values)));
        }
        layout.place(view, () -> new MenuContext(configured, view.viewer(), view, values));
        if (refreshTicks > 0) {
            view.refreshEvery(refreshTicks);
        }
        if (cooldownTicks > 0) {
            view.cooldown(cooldownTicks);
        }
        view.onOpen(player -> whenOpened.run(new MenuContext(configured, player, view, values)));
        view.onClose(player -> whenClosed.run(new MenuContext(configured, player, null, values)));
    }

    private Consumer<Menu> field(Settings settings) {
        if (!arguments.isEmpty()) {
            throw settings.problem("field", "a menu with arguments cannot be kept in a field");
        }
        return settings.checked("field", () -> settings.owner().field(settings.field("field")));
    }

    private Map<String, Object> parse(String... typed) {
        if (typed.length != arguments.size()) {
            throw new IllegalArgumentException(arguments.isEmpty()
                    ? "This menu takes no arguments"
                    : "This menu needs: " + String.join(", ", arguments.keySet()));
        }
        Map<String, Object> values = new LinkedHashMap<>();
        arguments.forEach((name, argument) -> values.put(name, parse(name, argument, typed[values.size()])));
        return values;
    }

    private static Object parse(String name, Argument argument, String typed) {
        try {
            return argument.parse(typed);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + ": " + e.getMessage(), e);
        }
    }

    private static WindowType window(Settings settings) {
        String id = settings.has("type") ? settings.string("type") : WindowType.CHEST.id();
        return Stream.of(WindowType.CHEST, WindowType.HOPPER, WindowType.DISPENSER, WindowType.DROPPER)
                .filter(type -> type.id().equals(id))
                .findFirst()
                .orElseThrow(() -> settings.problem("type", "expected chest, hopper, dispenser or dropper, got " + id));
    }

    private static Layout layout(Settings settings, Map<String, Layout> patterns) {
        if (!settings.has("pattern")) {
            return new Layout(settings);
        }
        if (settings.has("layout")) {
            throw settings.problem("layout", "the pattern already has one");
        }
        String name = settings.string("pattern");
        Layout pattern = patterns.get(name);
        if (pattern == null) {
            throw settings.problem("pattern", "there is no pattern named " + name);
        }
        return pattern.with(settings);
    }
}
