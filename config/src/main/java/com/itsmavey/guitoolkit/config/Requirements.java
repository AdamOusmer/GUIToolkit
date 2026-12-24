package com.itsmavey.guitoolkit.config;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Reads requirements. All in a list must pass, and at least {@code minimum} in a map with {@code of}.
 */
final class Requirements {

    private Requirements() {
    }

    static Requirement read(Settings settings, String key) {
        List<Requirement> all = readList(settings, key);
        return atLeast(all.size(), all);
    }

    private static List<Requirement> readList(Settings settings, String key) {
        return settings.entries(key).stream().map(Requirements::readOne).collect(Collectors.toList());
    }

    private static Requirement readOne(Settings settings) {
        Requirement requirement = settings.has("of")
                ? readGroup(settings)
                : settings.create(Extensions::requirements, RequirementType::create);
        return settings.flag("not") ? context -> !requirement.test(context) : requirement;
    }

    private static Requirement readGroup(Settings settings) {
        List<Requirement> group = readList(settings, "of");
        if (group.isEmpty()) {
            throw settings.problem("of", "needs at least one requirement");
        }
        return atLeast(settings.integer("minimum", 1, 1, group.size()), group);
    }

    private static Requirement atLeast(int minimum, List<Requirement> requirements) {
        return context -> requirements.stream().filter(requirement -> requirement.test(context)).limit(minimum).count() == minimum;
    }
}
