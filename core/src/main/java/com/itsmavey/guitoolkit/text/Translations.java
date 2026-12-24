package com.itsmavey.guitoolkit.text;

import java.util.Collections;
import java.util.HashMap;
import java.util.IllegalFormatException;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Texts by language. Lookups fall back from {@code fr_ca} to {@code fr}, then to the default language, then to the key itself.
 */
public final class Translations {

    public static final String BACK = "guitoolkit.back";
    public static final String NEXT_PAGE = "guitoolkit.next-page";
    public static final String PREVIOUS_PAGE = "guitoolkit.previous-page";
    public static final String PAGE = "guitoolkit.page";
    public static final String COUNTER_VALUE = "guitoolkit.counter-value";
    public static final String PROMPT_TITLE = "guitoolkit.prompt-title";
    public static final String PROMPT_CONFIRM = "guitoolkit.prompt-confirm";
    public static final String PROMPT_CANCELLED = "guitoolkit.prompt-cancelled";

    private static final String ENGLISH = "en";
    private static final Translations BUILT_IN =
            new Translations(ENGLISH, Collections.singletonMap(ENGLISH, builtInTexts()));

    private final String defaultLanguage;
    private final Map<String, Map<String, String>> languages;

    private Translations(String defaultLanguage, Map<String, Map<String, String>> languages) {
        this.defaultLanguage = defaultLanguage;
        this.languages = languages;
    }

    public static Translations english() {
        return BUILT_IN;
    }

    public Translations with(String language, Map<String, String> texts) {
        Objects.requireNonNull(texts, "texts");
        String key = normalized(language);
        Map<String, String> merged = new HashMap<>(languages.getOrDefault(key, Collections.emptyMap()));
        merged.putAll(texts);
        Map<String, Map<String, String>> copy = new HashMap<>(languages);
        copy.put(key, merged);
        return new Translations(defaultLanguage, copy);
    }

    public Translations with(String language, String key, String text) {
        return with(language, Collections.singletonMap(
                Objects.requireNonNull(key, "key"), Objects.requireNonNull(text, "text")));
    }

    public Translations withDefault(String language) {
        String key = normalized(language);
        if (!languages.containsKey(key)) {
            throw new IllegalArgumentException("No texts were added for language " + language);
        }
        return new Translations(key, languages);
    }

    public String text(String language, String key, Object... arguments) {
        String format = find(language == null ? defaultLanguage : normalized(language), key);
        return Legacy.colored(arguments.length == 0 ? format : filled(key, format, arguments));
    }

    private String find(String language, String key) {
        for (String candidate : new String[]{language, language.split("_", 2)[0], defaultLanguage, ENGLISH}) {
            String text = languages.getOrDefault(candidate, Collections.emptyMap()).get(key);
            if (text != null) {
                return text;
            }
        }
        return key;
    }

    private static String filled(String key, String format, Object[] arguments) {
        try {
            return String.format(Locale.ROOT, format, arguments);
        } catch (IllegalFormatException e) {
            throw new IllegalArgumentException("Text " + key + " cannot be filled in: " + format, e);
        }
    }

    private static String normalized(String language) {
        return Objects.requireNonNull(language, "language").toLowerCase(Locale.ROOT).replace('-', '_');
    }

    private static Map<String, String> builtInTexts() {
        Map<String, String> texts = new HashMap<>();
        texts.put(BACK, "&fBack");
        texts.put(NEXT_PAGE, "&fNext page");
        texts.put(PREVIOUS_PAGE, "&fPrevious page");
        texts.put(PAGE, "&fPage %s of %s");
        texts.put(COUNTER_VALUE, "&7Current value: &f%s");
        texts.put(PROMPT_TITLE, "Enter a value");
        texts.put(PROMPT_CONFIRM, "&aClick to confirm");
        texts.put(PROMPT_CANCELLED, "&cCancelled.");
        return texts;
    }
}
