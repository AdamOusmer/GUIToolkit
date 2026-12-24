package com.itsmavey.guitoolkit.config;

final class BuiltInRequirements {

    private BuiltInRequirements() {
    }

    static void register(Registry<RequirementType> requirements) {
        requirements.register("permission", settings -> {
            Text permission = settings.plainText("value");
            return context -> context.player().hasPermission(permission.in(context));
        });
        requirements.register("equals", settings -> {
            Text left = settings.plainText("left");
            Text right = settings.plainText("right");
            return context -> left.in(context).equals(right.in(context));
        });
        requirements.register("at-least", settings -> {
            Text value = settings.plainText("value");
            Text amount = settings.plainText("amount");
            return context -> number(value.in(context)) >= number(amount.in(context));
        });
    }

    private static double number(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("at-least needs numbers, got " + text);
        }
    }
}
