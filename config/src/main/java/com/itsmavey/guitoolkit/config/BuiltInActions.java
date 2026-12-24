package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.MenuView;
import org.bukkit.Bukkit;
import org.bukkit.Sound;

import java.util.List;
import java.util.stream.Collectors;

final class BuiltInActions {

    private BuiltInActions() {
    }

    static void register(Registry<ActionType> actions) {
        actions.register("message", settings -> {
            Text message = settings.text("value");
            return context -> context.player().sendMessage(message.in(context));
        });
        actions.register("command", settings -> {
            Text command = settings.plainText("value");
            return context -> context.player().performCommand(command.in(context));
        });
        actions.register("console", settings -> {
            Text command = settings.plainText("value");
            return context -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.in(context));
        });
        actions.register("sound", BuiltInActions::sound);
        actions.register("book", BuiltInActions::book);
        actions.register("open", settings -> {
            String menu = settings.menu("value");
            List<Text> arguments = settings.plainTexts("arguments");
            return context -> context.open(menu, arguments.stream().map(argument -> argument.in(context)).toArray(String[]::new));
        });
        actions.register("back", settings -> context -> context.view().ifPresent(MenuView::back));
        actions.register("close", settings -> context -> context.view().ifPresent(MenuView::close));
        actions.register("refresh", settings -> context -> context.view().ifPresent(MenuView::refresh));
        actions.register("stop", settings -> MenuContext::stop);
    }

    private static Action book(Settings settings) {
        List<Text> pages = settings.texts("pages");
        if (pages.isEmpty()) {
            throw settings.problem("pages", "needs at least one page");
        }
        return context -> context.menus().showBook(context.player(),
                pages.stream().map(page -> page.in(context)).collect(Collectors.toList()));
    }

    private static Action sound(Settings settings) {
        Sound sound = settings.constant("value", Sound.class);
        float volume = (float) settings.decimal("volume", 1);
        float pitch = (float) settings.decimal("pitch", 1);
        return context -> context.player().playSound(context.player().getLocation(), sound, volume, pitch);
    }
}
