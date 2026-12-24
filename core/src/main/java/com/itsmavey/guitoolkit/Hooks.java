package com.itsmavey.guitoolkit;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class Hooks {

    private final MenuView view;
    private final List<Consumer<Player>> open = new ArrayList<>();
    private final List<Consumer<MenuView>> resume = new ArrayList<>();
    private final List<Runnable> refresh = new ArrayList<>();
    private final List<Consumer<Player>> close = new ArrayList<>();
    private final List<BiConsumer<Player, Integer>> trade = new ArrayList<>();
    private final List<MenuView.EffectHandler> effects = new ArrayList<>();
    private boolean refreshing;

    Hooks(MenuView view) {
        this.view = view;
    }

    void onOpen(Consumer<Player> action) {
        open.add(Objects.requireNonNull(action, "action"));
    }

    void onResume(Consumer<MenuView> action) {
        resume.add(Objects.requireNonNull(action, "action"));
    }

    void onRefresh(Runnable action) {
        refresh.add(Objects.requireNonNull(action, "action"));
    }

    void onClose(Consumer<Player> action) {
        close.add(Objects.requireNonNull(action, "action"));
    }

    void onTradeSelected(BiConsumer<Player, Integer> action) {
        trade.add(Objects.requireNonNull(action, "action"));
    }

    void onEffectsChosen(MenuView.EffectHandler action) {
        effects.add(Objects.requireNonNull(action, "action"));
    }

    void opened() {
        run("open", open, hook -> hook.accept(view.viewer()));
    }

    void resumed(MenuView left) {
        run("resume", resume, hook -> hook.accept(left));
    }

    /**
     * A hook may refresh the menu again, which must not run the hooks once more.
     */
    void refreshed() {
        if (!refreshing) {
            refreshing = true;
            run("refresh", refresh, Runnable::run);
            refreshing = false;
        }
    }

    void closed() {
        run("close", close, hook -> hook.accept(view.viewer()));
    }

    void tradeSelected(int index) {
        run("select a trade in", trade, hook -> hook.accept(view.viewer(), index));
    }

    void effectsChosen(int primary, int secondary) {
        run("choose effects in", effects, hook -> hook.chosen(view.viewer(), primary, secondary));
    }

    private <H> void run(String action, List<H> hooks, Consumer<H> call) {
        hooks.forEach(hook -> view.menus().guard(action + " " + view, () -> call.accept(hook)));
    }
}
