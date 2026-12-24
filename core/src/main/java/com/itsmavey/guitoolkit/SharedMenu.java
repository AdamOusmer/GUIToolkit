package com.itsmavey.guitoolkit;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A menu that several players look at together. One instance is one gathering, so what they share belongs in its fields,
 * usually as states. Players may come and go at any time.
 */
public abstract class SharedMenu extends MenuTemplate {

    private final Map<Player, MenuView> views = new LinkedHashMap<>();

    protected SharedMenu(Function<Consumer<MenuView>, Menu> window) {
        super(window);
    }

    /**
     * Runs when the first player arrives, before any action of {@link MenuView#onOpen}.
     */
    protected void started() {
    }

    /**
     * Runs when the last player has left, after {@link #closed}.
     */
    protected void ended() {
    }

    public final List<Player> viewers() {
        return new ArrayList<>(views.keySet());
    }

    /**
     * Does the same for everyone who is here, such as {@code MenuView::close}. Main thread only.
     */
    public final void forEveryone(Consumer<MenuView> action) {
        new ArrayList<>(views.values()).forEach(action);
    }

    @Override
    protected void layOut(MenuView view) {
        view.attach(new Presence(view));
        view.onOpen(player -> {
            boolean first = views.isEmpty();
            views.put(player, view);
            if (first) {
                started();
            }
        });
        super.layOut(view);
        view.onClose(player -> {
            views.remove(player);
            if (views.isEmpty()) {
                ended();
            }
        });
    }

    /**
     * Follows a player whose view was replaced by one with another number of rows.
     */
    private final class Presence implements Attachment {

        private final MenuView view;

        private Presence(MenuView view) {
            this.view = view;
        }

        @Override
        public void start() {
            views.replace(view.viewer(), view);
        }

        @Override
        public void stop() {
        }
    }
}
