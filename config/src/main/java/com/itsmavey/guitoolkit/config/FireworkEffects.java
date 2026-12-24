package com.itsmavey.guitoolkit.config;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class FireworkEffects {

    private FireworkEffects() {
    }

    static FireworkEffect read(Settings settings) {
        List<Color> colors = colors(settings, "colors");
        if (colors.isEmpty()) {
            throw settings.problem("colors", "needs at least one colour");
        }
        return FireworkEffect.builder()
                .with(settings.constant("type", FireworkEffect.Type.class))
                .flicker(settings.flag("flicker"))
                .trail(settings.flag("trail"))
                .withColor(colors)
                .withFade(colors(settings, "fade-colors"))
                .build();
    }

    static Map<String, Object> write(FireworkEffect effect) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("type", effect.getType().name());
        values.put("flicker", effect.hasFlicker());
        values.put("trail", effect.hasTrail());
        values.put("colors", hex(effect.getColors()));
        values.put("fade-colors", hex(effect.getFadeColors()));
        return values;
    }

    private static List<Color> colors(Settings settings, String key) {
        return settings.strings(key).stream().map(text -> MetaFormat.color(settings, key, text)).collect(Collectors.toList());
    }

    private static List<String> hex(List<Color> colors) {
        return colors.stream().map(MetaFormat::hex).collect(Collectors.toList());
    }
}
