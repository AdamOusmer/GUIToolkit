package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.text.Translations;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads one file per language, such as {@code en.yml} or {@code fr_ca.json}. Nested keys are joined with dots.
 */
public final class LanguageFolder {

    private LanguageFolder() {
    }

    public static Translations load(Path folder) {
        Translations translations = Translations.english();
        for (Path file : ConfigFiles.in(folder, ".yml", ".json")) {
            String name = file.getFileName().toString();
            Map<String, String> texts = new LinkedHashMap<>();
            flatten("", name.endsWith(".json") ? readJson(file, name) : ConfigFiles.readYaml(file, name), texts);
            translations = translations.with(ConfigFiles.nameWithoutExtension(file), texts);
        }
        return translations;
    }

    private static Map<String, Object> readJson(Path file, String name) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Object json = new JSONParser().parse(reader);
            if (!(json instanceof Map)) {
                throw new MenuConfigException(name, "", "expected a map, got " + json);
            }
            return ConfigFiles.plain((Map<?, ?>) json);
        } catch (IOException | ParseException e) {
            throw ConfigFiles.unreadable(name, e);
        }
    }

    private static void flatten(String prefix, Map<?, ?> nested, Map<String, String> texts) {
        nested.forEach((key, value) -> {
            if (value instanceof Map) {
                flatten(prefix + key + ".", (Map<?, ?>) value, texts);
            } else {
                texts.put(prefix + key, String.valueOf(value));
            }
        });
    }
}
