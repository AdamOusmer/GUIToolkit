package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import org.bukkit.entity.Player;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/**
 * Menus written in {@code menus/*.yml}. Layouts that several menus share are written in {@code patterns/*.yml}.
 */
public final class ConfiguredMenus {

    private static final String YAML = ".yml";

    private final Menus menus;
    private final Path folder;
    private final Extensions extensions;
    private volatile Map<String, MenuDefinition> definitions = Collections.emptyMap();

    private ConfiguredMenus(Menus menus, Path folder, Extensions extensions) {
        this.menus = Objects.requireNonNull(menus, "menus");
        this.folder = Objects.requireNonNull(folder, "folder");
        this.extensions = Objects.requireNonNull(extensions, "extensions");
    }

    public static ConfiguredMenus load(Menus menus, Path folder, Extensions extensions) {
        ConfiguredMenus configured = new ConfiguredMenus(menus, folder, extensions);
        configured.reload();
        return configured;
    }

    /**
     * Reads every file again. After a mistake, this throws a {@link MenuConfigException} and the menus stay as they were.
     */
    public void reload() {
        Loading loading = new Loading(extensions);
        Map<String, Layout> patterns = read(loading, "patterns", Layout::new);
        Map<String, MenuDefinition> loaded = read(loading, "menus", settings -> new MenuDefinition(settings, patterns));
        loading.checkReferences(loaded.keySet());
        definitions = loaded;
        loaded.values().forEach(definition -> definition.keepInField(this));
    }

    public void open(Player player, String id, String... arguments) {
        menus.open(player, menu(id, arguments));
    }

    /**
     * Throws an {@link IllegalArgumentException} fit for the player when the arguments are wrong.
     */
    public Menu menu(String id, String... arguments) {
        return definition(id).menu(this, arguments);
    }

    public Set<String> ids() {
        return Collections.unmodifiableSet(definitions.keySet());
    }

    Menus menus() {
        return menus;
    }

    List<String> suggestions(String id, int argument) {
        return definition(id).suggestions(argument);
    }

    private MenuDefinition definition(String id) {
        MenuDefinition definition = definitions.get(id);
        if (definition == null) {
            throw new IllegalArgumentException("There is no menu named " + id);
        }
        return definition;
    }

    private <T> Map<String, T> read(Loading loading, String directory, Function<Settings, T> reader) {
        Map<String, T> results = new LinkedHashMap<>();
        for (Path file : ConfigFiles.in(folder.resolve(directory), YAML)) {
            String name = directory + "/" + file.getFileName();
            Settings settings = new Settings(loading, name, "", ConfigFiles.readYaml(file, name));
            results.put(ConfigFiles.nameWithoutExtension(file), reader.apply(settings));
            settings.rejectUnreadKeys();
        }
        return results;
    }
}
