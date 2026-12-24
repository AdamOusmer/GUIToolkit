package com.itsmavey.guitoolkit.config;

import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.meta.BannerMeta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

final class BannerFormat extends MetaFormat<BannerMeta> {

    BannerFormat() {
        super("banner", BannerMeta.class);
    }

    @Override
    Consumer<BannerMeta> read(Settings settings, String key) {
        Settings banner = settings.section(key);
        DyeColor base = banner.has("base") ? banner.constant("base", DyeColor.class) : null;
        List<Pattern> patterns = banner.strings("patterns").stream().map(text -> pattern(banner, text)).collect(Collectors.toList());
        return meta -> {
            if (base != null) {
                meta.setBaseColor(base);
            }
            meta.setPatterns(patterns);
        };
    }

    @Override
    Object write(BannerMeta meta) {
        Map<String, Object> banner = new LinkedHashMap<>();
        if (meta.getBaseColor() != null) {
            banner.put("base", meta.getBaseColor().name());
        }
        banner.put("patterns", meta.getPatterns().stream()
                .map(pattern -> pattern.getPattern() + " " + pattern.getColor()).collect(Collectors.toList()));
        return banner;
    }

    private static Pattern pattern(Settings banner, String text) {
        String[] words = text.trim().split("\\s+");
        if (words.length != 2) {
            throw banner.problem("patterns", "expected a pattern and a colour like STRIPE_TOP RED, got " + text);
        }
        return new Pattern(banner.constant("patterns", words[1], DyeColor.class), banner.constant("patterns", words[0], PatternType.class));
    }
}
