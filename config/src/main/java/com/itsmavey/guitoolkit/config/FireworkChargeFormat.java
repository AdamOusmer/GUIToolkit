package com.itsmavey.guitoolkit.config;

import org.bukkit.FireworkEffect;
import org.bukkit.inventory.meta.FireworkEffectMeta;

import java.util.function.Consumer;

final class FireworkChargeFormat extends MetaFormat<FireworkEffectMeta> {

    FireworkChargeFormat() {
        super("firework-charge", FireworkEffectMeta.class);
    }

    @Override
    Consumer<FireworkEffectMeta> read(Settings settings, String key) {
        FireworkEffect effect = FireworkEffects.read(settings.section(key));
        return meta -> meta.setEffect(effect);
    }

    @Override
    Object write(FireworkEffectMeta meta) {
        return meta.hasEffect() ? FireworkEffects.write(meta.getEffect()) : null;
    }
}
