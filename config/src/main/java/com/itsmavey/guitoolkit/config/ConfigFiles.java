package com.itsmavey.guitoolkit.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reads files into plain maps and lists. Map keys without a value are left out.
 */
final class ConfigFiles {

    private static final char NO_SEPARATOR = '\0';

    private ConfigFiles() {
    }

    /**
     * Files with one of these extensions, in alphabetical order. Empty when there is no such folder.
     */
    static List<Path> in(Path folder, String... extensions) {
        if (!Files.isDirectory(folder)) {
            return Collections.emptyList();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> Arrays.stream(extensions).anyMatch(file.toString()::endsWith))
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw unreadable(folder.getFileName().toString(), e);
        }
    }

    static String nameWithoutExtension(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, name.lastIndexOf('.'));
    }

    static Map<String, Object> readYaml(Path file, String name) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().pathSeparator(NO_SEPARATOR);
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            yaml.load(reader);
        } catch (IOException | InvalidConfigurationException e) {
            throw unreadable(name, e);
        }
        return plain(yaml);
    }

    static Map<String, Object> plain(ConfigurationSection section) {
        return plain(section.getValues(false));
    }

    static Map<String, Object> plain(Map<?, ?> map) {
        Map<String, Object> plain = new LinkedHashMap<>();
        map.forEach((key, value) -> {
            if (value != null) {
                plain.put(String.valueOf(key), plain(value));
            }
        });
        return plain;
    }

    static MenuConfigException unreadable(String name, Exception cause) {
        MenuConfigException unreadable = new MenuConfigException(name, "", "could not be read: " + cause);
        unreadable.initCause(cause);
        return unreadable;
    }

    private static Object plain(Object value) {
        if (value instanceof ConfigurationSection) {
            return plain((ConfigurationSection) value);
        }
        if (value instanceof Map) {
            return plain((Map<?, ?>) value);
        }
        if (value instanceof List) {
            return ((List<?>) value).stream().map(element -> element == null ? "" : plain(element)).collect(Collectors.toList());
        }
        return value;
    }
}
