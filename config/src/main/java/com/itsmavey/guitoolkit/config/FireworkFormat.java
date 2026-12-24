package com.itsmavey.guitoolkit.config;

import org.bukkit.FireworkEffect;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

final class FireworkFormat extends MetaFormat<FireworkMeta> {

    private static final int MAX_POWER = 127;

    FireworkFormat() {
        super("firework", FireworkMeta.class);
    }

    @Override
    Consumer<FireworkMeta> read(Settings settings, String key) {
        Settings firework = settings.section(key);
        int power = firework.integer("power", 1, 0, MAX_POWER);
        List<FireworkEffect> effects = firework.sections("effects").stream().map(FireworkEffects::read).collect(Collectors.toList());
        return meta -> {
            meta.setPower(power);
            meta.addEffects(effects);
        };
    }

    @Override
    Object write(FireworkMeta meta) {
        Map<String, Object> firework = new LinkedHashMap<>();
        firework.put("power", meta.getPower());
        firework.put("effects", meta.getEffects().stream().map(FireworkEffects::write).collect(Collectors.toList()));
        return firework;
    }
}
