package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.MenuEvents;
import com.itsmavey.guitoolkit.platform.Platform;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.platform.Window;
import com.itsmavey.guitoolkit.platform.WindowFactory;
import com.itsmavey.guitoolkit.platform.WindowInput;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.Subscription;
import com.itsmavey.guitoolkit.text.Legacy;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.stream.Collectors;

/**
 * Opens menus for one plugin. Opening, closing, prompting and showing a book may be done from any thread; everything else
 * belongs on the main thread.
 */
public final class Menus {

    private final Platform platform;
    private final Painter painter;
    private final Events events = new Events();
    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();
    private final Map<WindowType, WindowFactory> windows = new ConcurrentHashMap<>();
    private final Map<Prompt.Kind, PromptProvider> prompts = new EnumMap<>(Prompt.Kind.class);
    private final List<Feature> features = new ArrayList<>();
    private final Set<MenuView> ticking = new LinkedHashSet<>();
    private Translations translations = Translations.english();
    private Function<Player, String> languages = player -> null;
    private Subscription clock;
    private volatile boolean stopped;

    public Menus(Platform platform) {
        this.platform = Objects.requireNonNull(platform, "platform");
        this.painter = new Painter(platform.items(), platform.skins());
        register(Prompt.Kind.ANVIL, new AnvilPrompts(this));
    }

    public void open(Player player, Menu menu) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(menu, "menu");
        whileOnline(player, session -> session.next(() -> session.open(menu, null)));
    }

    /**
     * Opens the menu for several players. Each gets their own view; states and storages created outside the layout are shared.
     */
    public void open(Collection<? extends Player> players, Menu menu) {
        players.forEach(player -> open(player, menu));
    }

    /**
     * Closes whatever menu or prompt this plugin shows the player.
     */
    public void close(Player player) {
        onMainThread(() -> find(player).ifPresent(session -> session.next(session::end)));
    }

    /**
     * Asks a player for text, with or without a menu open. An open menu comes back afterwards.
     */
    public void prompt(Player player, Prompt prompt, BiConsumer<Player, String> onAnswer) {
        Objects.requireNonNull(prompt, "prompt");
        Objects.requireNonNull(onAnswer, "onAnswer");
        whileOnline(player, session -> session.next(() -> session.prompt(Collections.singletonList(prompt),
                (answering, answers) -> onAnswer.accept(answering, answers.get(0)))));
    }

    /**
     * Closes the player's menu and shows them pages to read. The server never learns when they put the book away.
     */
    public void showBook(Player player, List<String> pages) {
        if (pages.isEmpty()) {
            throw new IllegalArgumentException("A book needs at least one page");
        }
        List<String> colored = pages.stream().map(Legacy::colored).collect(Collectors.toList());
        whileOnline(player, session -> session.next(() -> {
            session.end();
            platform.books().show(session.viewer(), colored);
        }));
    }

    /**
     * The menu a player has on screen. Main thread only.
     */
    public Optional<MenuView> viewOf(Player player) {
        return find(player).map(Session::active).filter(MenuView::isOpen);
    }

    /**
     * Every open view of a menu. Main thread only.
     */
    public List<MenuView> viewsOf(Menu menu) {
        List<MenuView> views = new ArrayList<>();
        for (Session session : sessions.values()) {
            MenuView view = session.active();
            if (view != null && view.menu() == menu && view.isOpen()) {
                views.add(view);
            }
        }
        return views;
    }

    /**
     * Builds a real stack, for example to hand it to a player. The head of a player given by id shows its skin only
     * in menus; give the name for a head that leaves them.
     */
    public ItemStack stack(Item item) {
        return platform.items().render(item);
    }

    /**
     * Reads back a value stored with {@link Item#tag}.
     */
    public Optional<Object> tag(ItemStack stack, String key) {
        return platform.items().tag(stack, key);
    }

    /**
     * Reads the base64 texture of a player head.
     */
    public Optional<String> texture(ItemStack head) {
        return platform.items().texture(head);
    }

    public String text(Player player, String key, Object... arguments) {
        return translations.text(languages.apply(player), key, arguments);
    }

    /**
     * Sets the texts to use and how to find a player's language. The function may return null for the default language.
     */
    public void language(Translations translations, Function<Player, String> languages) {
        this.translations = Objects.requireNonNull(translations, "translations");
        this.languages = Objects.requireNonNull(languages, "languages");
    }

    public void install(Feature feature) {
        Objects.requireNonNull(feature, "feature");
        if (features.contains(feature)) {
            throw new IllegalStateException(feature + " is already installed");
        }
        features.add(feature);
    }

    public void register(WindowType type, WindowFactory factory) {
        Objects.requireNonNull(factory, "factory");
        if (windows.putIfAbsent(type, factory) != null) {
            throw new IllegalStateException("A factory for " + type + " windows is already registered");
        }
    }

    public void register(Prompt.Kind kind, PromptProvider provider) {
        Objects.requireNonNull(provider, "provider");
        if (prompts.putIfAbsent(kind, provider) != null) {
            throw new IllegalStateException("A provider for " + kind + " prompts is already registered");
        }
    }

    /**
     * Where the server adapter reports clicks, closed windows and leaving players.
     */
    public MenuEvents events() {
        return events;
    }

    public Scheduler scheduler() {
        return platform.scheduler();
    }

    /**
     * Closes every menu. Nothing opens afterwards. Call it on the main thread when the plugin is disabled.
     */
    public void shutdown() {
        if (stopped) {
            return;
        }
        stopped = true;
        for (Session session : new ArrayList<>(sessions.values())) {
            guard("close the menu of " + session.viewer().getName(), session::end);
        }
        sessions.clear();
        ticking.clear();
        updateClock();
    }

    boolean isStopped() {
        return stopped;
    }

    Session session(Player player) {
        Session known = sessions.get(player.getUniqueId());
        if (known != null && known.viewer() == player) {
            return known;
        }
        Session created = new Session(this, player);
        sessions.put(player.getUniqueId(), created);
        return created;
    }

    Painter painter() {
        return painter;
    }

    Window window(Player viewer, WindowSpec spec, WindowInput input) {
        WindowFactory factory = windows.get(spec.type());
        if (factory == null) {
            throw new IllegalStateException("No factory is registered for " + spec.type() + " windows");
        }
        return factory.create(viewer, spec, input);
    }

    PromptProvider prompts(Prompt.Kind kind) {
        PromptProvider provider = prompts.get(kind);
        if (provider == null) {
            throw new IllegalStateException("No provider is registered for " + kind + " prompts");
        }
        return provider;
    }

    void ticking(MenuView view, boolean active) {
        if (active && !stopped) {
            ticking.add(view);
        } else {
            ticking.remove(view);
        }
        updateClock();
    }

    boolean allows(MenuView view, Click click) {
        for (Feature feature : features) {
            boolean[] allowed = {true};
            guard("run " + feature + " on a click", () -> allowed[0] = feature.clicked(view, click));
            if (!allowed[0]) {
                return false;
            }
        }
        return true;
    }

    void announceOpened(MenuView view) {
        features.forEach(feature -> guard("run " + feature + " on an opened menu", () -> feature.opened(view)));
    }

    void announceClosed(MenuView view) {
        features.forEach(feature -> guard("run " + feature + " on a closed menu", () -> feature.closed(view)));
    }

    /**
     * Runs code this library does not control. Returns false when it failed.
     */
    boolean guard(String action, Runnable code) {
        try {
            code.run();
            return true;
        } catch (RuntimeException | LinkageError e) {
            report(action, e);
            return false;
        }
    }

    void report(String action, Throwable failure) {
        platform.logger().log(Level.SEVERE, "Could not " + action, failure);
    }

    private Optional<Session> find(Player player) {
        return Optional.ofNullable(sessions.get(player.getUniqueId()));
    }

    /**
     * Looks the player up again: a plugin may still hold the object from before they left and came back.
     */
    private void whileOnline(Player player, Consumer<Session> action) {
        onMainThread(() -> {
            Player online = player.getServer().getPlayer(player.getUniqueId());
            if (online != null) {
                action.accept(session(online));
            }
        });
    }

    private void onMainThread(Runnable action) {
        if (stopped) {
            return;
        }
        if (scheduler().isMainThread()) {
            action.run();
        } else {
            scheduler().soon(action);
        }
    }

    private void updateClock() {
        if (ticking.isEmpty() && clock != null) {
            clock.cancel();
            clock = null;
        } else if (!ticking.isEmpty() && clock == null) {
            clock = scheduler().everyTick(() -> new ArrayList<>(ticking).forEach(MenuView::tick));
        }
    }

    private final class Events implements MenuEvents {

        @Override
        public boolean click(Player player, int slot, ClickType type, InventoryAction action, int hotbarButton) {
            Optional<MenuView> open = viewOf(player);
            if (!open.isPresent()) {
                return false;
            }
            MenuView view = open.get();
            view.flush();
            boolean cancel = view.clicks().click(new Click(view, slot, type, action, hotbarButton));
            view.flush();
            view.answer(cancel, action == InventoryAction.NOTHING || view.menu().window().clientResult().isPresent());
            return cancel;
        }

        @Override
        public boolean drag(Player player, Set<Integer> slots, DragType type) {
            Optional<MenuView> open = viewOf(player);
            if (!open.isPresent()) {
                return false;
            }
            MenuView view = open.get();
            boolean cancel = view.clicks().drag(slots, type);
            view.answer(true, view.menu().window().clientResult().isPresent());
            return cancel;
        }

        @Override
        public void closed(Player player) {
            find(player).ifPresent(Session::closed);
        }

        @Override
        public void interrupted(Player player) {
            find(player).ifPresent(Session::interrupted);
        }

        @Override
        public void died(Player player) {
            find(player).ifPresent(Session::died);
        }

        @Override
        public void quit(Player player) {
            Session session = sessions.remove(player.getUniqueId());
            if (session != null) {
                session.quit();
            }
        }
    }
}
