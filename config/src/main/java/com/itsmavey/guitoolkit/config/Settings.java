package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.text.Legacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * One map in a file. A missing value, a value of the wrong kind and a key that nobody read all fail with the file and the
 * path to the mistake.
 */
public final class Settings {

    private static final String TYPE = "type";
    private static final String VALUE = "value";

    private final Loading loading;
    private final String file;
    private final String path;
    private final Map<String, Object> values;
    private final Set<String> read = new HashSet<>();
    private final List<Settings> children = new ArrayList<>();

    Settings(Loading loading, String file, String path, Map<String, Object> values) {
        this.loading = loading;
        this.file = file;
        this.path = path;
        this.values = values;
    }

    public boolean has(String key) {
        return values.containsKey(key);
    }

    public Set<String> keys() {
        return Collections.unmodifiableSet(values.keySet());
    }

    public String string(String key) {
        return scalar(key, required(key));
    }

    /**
     * Empty when the key is missing. A single value counts as a list of one.
     */
    public List<String> strings(String key) {
        return list(key).stream().map(value -> scalar(key, value)).collect(Collectors.toList());
    }

    /**
     * A text for the player, coloured with {@code &}.
     */
    public Text text(String key) {
        return parse(key, string(key), Legacy::colored);
    }

    public List<Text> texts(String key) {
        return strings(key).stream().map(raw -> parse(key, raw, Legacy::colored)).collect(Collectors.toList());
    }

    /**
     * A text for something other than the player's eyes, such as a command. {@code &} stays as it is.
     */
    public Text plainText(String key) {
        return parse(key, string(key), UnaryOperator.identity());
    }

    public List<Text> plainTexts(String key) {
        return strings(key).stream().map(raw -> parse(key, raw, UnaryOperator.identity())).collect(Collectors.toList());
    }

    public double decimal(String key) {
        Object value = required(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        throw problem(key, "expected a number, got " + value);
    }

    public double decimal(String key, double fallback) {
        return has(key) ? decimal(key) : fallback;
    }

    public int integer(String key) {
        double value = decimal(key);
        if (value != (int) value) {
            throw problem(key, "expected a whole number, got " + required(key));
        }
        return (int) value;
    }

    public int integer(String key, int fallback, int minimum, int maximum) {
        int value = has(key) ? integer(key) : fallback;
        if (value < minimum || value > maximum) {
            throw problem(key, "must be between " + minimum + " and " + maximum + ", got " + value);
        }
        return value;
    }

    /**
     * False when the key is missing.
     */
    public boolean flag(String key) {
        Object value = has(key) ? required(key) : false;
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        throw problem(key, "expected true or false without quotes, got " + value);
    }

    public <E extends Enum<E>> E constant(String key, Class<E> type) {
        return constant(key, string(key), type);
    }

    /**
     * The id of another menu. Loading fails when there is no such menu.
     */
    public String menu(String key) {
        String menu = string(key);
        loading.refer(menu, problem(key, "there is no menu named " + menu));
        return menu;
    }

    public Settings section(String key) {
        return child(path(key), required(key));
    }

    /**
     * Empty when the key is missing. A single map counts as a list of one.
     */
    public List<Settings> sections(String key) {
        return children(key, UnaryOperator.identity());
    }

    public MenuConfigException problem(String key, String problem) {
        return new MenuConfigException(file, path(key), problem);
    }

    /**
     * Reads a list of actions or requirements, each written as {@code name}, {@code name: value} or a map with a type.
     */
    List<Settings> entries(String key) {
        return children(key, Settings::spelledOut);
    }

    /**
     * Reads a single action, item or content, written as in {@link #entries}.
     */
    Settings entry(String key) {
        List<Settings> entries = entries(key);
        if (entries.size() != 1) {
            throw problem(key, "expected one entry, got " + entries.size());
        }
        return entries.get(0);
    }

    Owner owner() {
        return loading.extensions().owner()
                .orElseThrow(() -> new IllegalArgumentException("the plugin did not set an owner for its menu files"));
    }

    /**
     * The field of the owner that keeps a menu. Loading fails when two menus name the same one.
     */
    String field(String key) {
        String field = string(key);
        if (!loading.claimField(field)) {
            throw problem(key, "another menu is already kept in " + field);
        }
        return field;
    }

    boolean isSection(String key) {
        return values.get(key) instanceof Map;
    }

    /**
     * Creates what this entry's {@code type} stands for.
     */
    <F, T> T create(Function<Extensions, Registry<F>> kind, BiFunction<F, Settings, T> factory) {
        String type = string(TYPE);
        F found = kind.apply(loading.extensions()).get(type).orElseThrow(() -> problem(TYPE, "unknown type " + type));
        return checked(TYPE, () -> factory.apply(found, this));
    }

    <E extends Enum<E>> E constant(String key, String name, Class<E> type) {
        try {
            return Enum.valueOf(type, name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw problem(key, "unknown " + type.getSimpleName() + " " + name);
        }
    }

    <T> T checked(String key, Supplier<T> source) {
        try {
            return source.get();
        } catch (IllegalArgumentException e) {
            throw problem(key, e.getMessage());
        }
    }

    void rejectUnreadKeys() {
        for (String key : values.keySet()) {
            if (!read.contains(key)) {
                throw problem(key, "unknown key");
            }
        }
        children.forEach(Settings::rejectUnreadKeys);
    }

    private Object required(String key) {
        Object value = values.get(key);
        if (value == null) {
            throw problem(key, "is missing");
        }
        read.add(key);
        return value;
    }

    private List<?> list(String key) {
        if (!has(key)) {
            return Collections.emptyList();
        }
        Object value = required(key);
        return value instanceof List ? (List<?>) value : Collections.singletonList(value);
    }

    private List<Settings> children(String key, UnaryOperator<Object> reading) {
        List<Settings> sections = new ArrayList<>();
        boolean isList = values.get(key) instanceof List;
        for (Object value : list(key)) {
            String childPath = isList ? path(key) + "[" + sections.size() + "]" : path(key);
            sections.add(child(childPath, reading.apply(value)));
        }
        return sections;
    }

    @SuppressWarnings("unchecked")
    private Settings child(String childPath, Object value) {
        if (!(value instanceof Map)) {
            throw new MenuConfigException(file, childPath, "expected a map, got " + value);
        }
        Settings child = new Settings(loading, file, childPath, (Map<String, Object>) value);
        children.add(child);
        return child;
    }

    private static Object spelledOut(Object raw) {
        if (raw instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) raw;
            return map.size() == 1 ? map.entrySet().stream().map(Settings::onlyEntry).findFirst().orElse(null) : raw;
        }
        String[] parts = String.valueOf(raw).split(":", 2);
        return parts.length == 1 ? Collections.singletonMap(TYPE, raw) : shortEntry(parts[0].trim(), parts[1].trim());
    }

    private static Map<?, ?> onlyEntry(Map.Entry<?, ?> only) {
        boolean isComplete = TYPE.equals(only.getKey()) || only.getValue() instanceof List;
        return isComplete ? Collections.singletonMap(only.getKey(), only.getValue()) : shortEntry(only.getKey(), only.getValue());
    }

    private static Map<String, Object> shortEntry(Object type, Object value) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put(TYPE, type);
        entry.put(VALUE, value);
        return entry;
    }

    private Text parse(String key, String raw, UnaryOperator<String> style) {
        return new Text(raw, style, token -> placeholder(key, token));
    }

    private Placeholder placeholder(String key, String token) {
        String[] parts = token.split(":", 2);
        String name = parts[0].trim();
        PlaceholderType type = loading.extensions().placeholders().get(name)
                .orElseThrow(() -> problem(key, "unknown placeholder " + name));
        return checked(key, () -> type.create(parts.length == 1 ? null : parts[1].trim()));
    }

    private String scalar(String key, Object value) {
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        throw problem(key, "expected text, got " + value + "; does it need quotes?");
    }

    private String path(String key) {
        return path.isEmpty() ? key : path + "." + key;
    }
}
