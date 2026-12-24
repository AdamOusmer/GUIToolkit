package com.itsmavey.guitoolkit.config;

import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Extra potion effects, each written as a type, seconds and a level, such as {@code SPEED 30 2}.
 */
final class PotionFormat extends MetaFormat<PotionMeta> {

    private static final double TICKS_PER_SECOND = 20;

    PotionFormat() {
        super("potion-effects", PotionMeta.class);
    }

    @Override
    Consumer<PotionMeta> read(Settings settings, String key) {
        List<PotionEffect> effects = settings.strings(key).stream().map(text -> effect(settings, key, text)).collect(Collectors.toList());
        return meta -> effects.forEach(effect -> meta.addCustomEffect(effect, true));
    }

    @Override
    Object write(PotionMeta meta) {
        return meta.hasCustomEffects() ? meta.getCustomEffects().stream().map(PotionFormat::text).collect(Collectors.toList()) : null;
    }

    private static PotionEffect effect(Settings settings, String key, String text) {
        String[] words = text.trim().split("\\s+");
        PotionEffectType type = PotionEffectType.getByName(words[0]);
        try {
            if (type != null && words.length == 3) {
                int ticks = (int) Math.round(Double.parseDouble(words[1]) * TICKS_PER_SECOND);
                return new PotionEffect(type, ticks, Integer.parseInt(words[2]) - 1);
            }
        } catch (NumberFormatException e) {
            throw settings.problem(key, "expected numbers after the type, got " + text);
        }
        throw settings.problem(key, "expected an effect like SPEED 30 2, got " + text);
    }

    private static String text(PotionEffect effect) {
        return effect.getType().getName() + " " + effect.getDuration() / TICKS_PER_SECOND + " " + (effect.getAmplifier() + 1);
    }
}
