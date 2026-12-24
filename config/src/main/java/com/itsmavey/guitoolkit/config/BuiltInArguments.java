package com.itsmavey.guitoolkit.config;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

final class BuiltInArguments {

    private BuiltInArguments() {
    }

    static void register(Registry<ArgumentType> arguments) {
        arguments.register("text", settings -> typed -> typed);
        arguments.register("number", BuiltInArguments::number);
        arguments.register("player", settings -> new OnlinePlayer());
        arguments.register("choice", Choice::new);
    }

    private static Argument number(Settings settings) {
        double minimum = settings.decimal("minimum", -Double.MAX_VALUE);
        double maximum = settings.decimal("maximum", Double.MAX_VALUE);
        return typed -> {
            double number;
            try {
                number = Double.parseDouble(typed);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(typed + " is not a number");
            }
            if (!(number >= minimum && number <= maximum)) {
                throw new IllegalArgumentException(typed + " is out of range");
            }
            return number;
        };
    }

    private static final class OnlinePlayer implements Argument {

        @Override
        public Object parse(String typed) {
            Player player = Bukkit.getPlayerExact(typed);
            if (player == null) {
                throw new IllegalArgumentException(typed + " is not online");
            }
            return player;
        }

        @Override
        public List<String> suggestions() {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        }
    }

    private static final class Choice implements Argument {

        private final List<String> choices;

        private Choice(Settings settings) {
            this.choices = settings.strings("choices");
            if (choices.isEmpty()) {
                throw settings.problem("choices", "needs at least one choice");
            }
        }

        @Override
        public Object parse(String typed) {
            return choices.stream().filter(typed::equalsIgnoreCase).findFirst().orElseThrow(() ->
                    new IllegalArgumentException(typed + " is not one of " + String.join(", ", choices)));
        }

        @Override
        public List<String> suggestions() {
            return choices;
        }
    }
}
