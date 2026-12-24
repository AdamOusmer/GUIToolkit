package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.Trade;
import com.itsmavey.guitoolkit.platform.Window;
import com.itsmavey.guitoolkit.platform.WindowInput;
import com.itsmavey.guitoolkit.platform.WindowProperty;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import com.itsmavey.guitoolkit.state.AsyncState;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.state.Subscription;
import com.itsmavey.guitoolkit.storage.Storage;
import com.itsmavey.guitoolkit.text.Legacy;
import com.itsmavey.guitoolkit.text.Translations;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * One menu opened for one player. Change it on the main thread; states and {@link #refresh()} may be used from any thread.
 */
public final class MenuView extends Pane {

    private static final int PLAYER_COLUMNS = 9;
    private static final int PLAYER_ROWS = 4;
    private static final long CORRECTION_NANOS = TimeUnit.SECONDS.toNanos(1);
    private static final Skull BACK_ICON =
            Skull.url("http://textures.minecraft.net/texture/f2eeefd986ad106434c64fac669f70ef88dc6bb6c82cbd7fa8d66436973db1ad");

    private final Session session;
    private final Menu menu;
    private final int rows;
    private final MenuView previous;
    private final Window window;
    private final int windowSize;
    private final Renderer renderer;
    private final List<Pane> layers = new ArrayList<>();
    private final ClickRouter clicks = new ClickRouter(this);
    private final List<Timer> timers = new ArrayList<>();
    private final List<Attachment> attachments = new ArrayList<>();
    private final Hooks hooks = new Hooks(this);
    private final Map<Ref<?>, List<Element>> assigned = new HashMap<>();
    private final MutableState<String> typedText = State.of("");
    private Pane playerInventory;
    private Runnable onEscape;
    private boolean cancelled;
    private boolean confirmed;
    private boolean opened;
    private boolean finished;
    private boolean live;
    private boolean revealing;
    private long correctedAt = System.nanoTime() - CORRECTION_NANOS;

    MenuView(Session session, Menu menu, int rows, MenuView previous) {
        super(null, menu.window().columns(), gridRows(menu, rows), gridSlots(menu, rows));
        this.session = session;
        this.menu = menu;
        this.rows = rows;
        this.previous = previous;
        WindowSpec spec = new WindowSpec(menu.window(), rows, menu.title(), menu.coversPlayerInventory());
        this.windowSize = spec.size();
        this.window = session.menus().window(session.viewer(), spec, new Input());
        layers.add(this);
        this.renderer = new Renderer(window, session.menus().scheduler(), layers, slotCount());
    }

    @Override
    public MenuView view() {
        return this;
    }

    public Player viewer() {
        return session.viewer();
    }

    public Menu menu() {
        return menu;
    }

    public Menus menus() {
        return session.menus();
    }

    /**
     * True while the player has this menu on screen.
     */
    public boolean isOpen() {
        return session.isActive(this) && window.isOpen();
    }

    public <E extends Element> E place(WindowSlot slot, E element) {
        return place(cell(slot), element);
    }

    /**
     * Shows the first slot of a storage in a named slot. Every other slot stays closed to items, also for shift clicks.
     */
    public StorageRegion storage(WindowSlot slot, Storage storage) {
        return new StorageRegion(this, new int[]{cell(slot)}, storage);
    }

    /**
     * Gives an element a name to find it by. Several elements may share one, such as those of a repeated widget.
     */
    public <E extends Element> E assign(Ref<E> ref, E element) {
        Objects.requireNonNull(element, "element");
        assigned.computeIfAbsent(Objects.requireNonNull(ref, "ref"), key -> new ArrayList<>()).add(element);
        return element;
    }

    /**
     * The element assigned last. Throws a {@link NoSuchElementException} when there is none.
     */
    public <E extends Element> E element(Ref<E> ref) {
        List<E> elements = elements(ref);
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Nothing in " + this + " was assigned to " + ref);
        }
        return elements.get(elements.size() - 1);
    }

    /**
     * Every element assigned to this name, in order.
     */
    @SuppressWarnings("unchecked")
    public <E extends Element> List<E> elements(Ref<E> ref) {
        return new ArrayList<>((List<E>) assigned.getOrDefault(ref, Collections.emptyList()));
    }

    /**
     * The player's own inventory as a separate 9x4 pane whose last row is the hotbar. The menu must use
     * {@link Menu#coverPlayerInventory()}.
     */
    public Pane playerInventory() {
        if (!menu.coversPlayerInventory()) {
            throw new IllegalStateException("Define the menu with coverPlayerInventory() first");
        }
        if (playerInventory == null) {
            int[] slots = new int[PlayerSlot.COUNT];
            Arrays.setAll(slots, index -> windowSize + index);
            playerInventory = new Pane(this, PLAYER_COLUMNS, PLAYER_ROWS, slots);
            layers.add(playerInventory);
        }
        return playerInventory;
    }

    /**
     * Changes the title. An open window keeps its contents and the item on the cursor.
     */
    public void title(String title) {
        requireMainThread();
        window.title(Legacy.colored(title));
        correctedAt = System.nanoTime();
    }

    public void title(Component title) {
        title(Legacy.from(title));
    }

    public void property(WindowProperty property, int value) {
        if (property.window() != menu.window()) {
            throw new IllegalArgumentException(property + " belongs to a " + property.window() + ", not to a " + menu.window());
        }
        requireMainThread();
        window.property(property.id(), value);
    }

    public void property(WindowProperty property, State<Integer> value) {
        follow(value, number -> property(property, number));
    }

    public void trades(List<Trade> trades) {
        requireMainThread();
        window.trades(new ArrayList<>(trades));
    }

    public void onTradeSelected(BiConsumer<Player, Integer> action) {
        hooks.onTradeSelected(action);
    }

    public void onEffectsChosen(EffectHandler action) {
        hooks.onEffectsChosen(action);
    }

    /**
     * What the player has typed into an anvil's rename field so far.
     */
    public State<String> typedText() {
        return typedText;
    }

    /**
     * A built-in or translated text in the player's language.
     */
    public String text(String key, Object... arguments) {
        return menus().text(viewer(), key, arguments);
    }

    /**
     * Runs the action with the state's value now and after every change, while this menu is on screen.
     */
    public <T> void follow(State<T> state, Consumer<? super T> action) {
        attach(new Follower<>(this, Objects.requireNonNull(state, "state"), Objects.requireNonNull(action, "action")));
    }

    /**
     * Computes a value off the main thread and shows the placeholder until it is ready. A failure is logged and keeps the
     * placeholder.
     */
    public <T> AsyncState<T> load(T placeholder, Supplier<? extends T> source) {
        Objects.requireNonNull(source, "source");
        return await(placeholder, () -> CompletableFuture.supplyAsync(source, menus().scheduler()::async));
    }

    public <T> AsyncState<T> await(T placeholder, Supplier<? extends CompletableFuture<? extends T>> source) {
        Objects.requireNonNull(source, "source");
        return new AsyncState<>(placeholder, () -> source.get().whenComplete((value, failure) -> {
            if (failure != null) {
                menus().report("load a value in " + this, failure);
            }
        }), this::onMainThread);
    }

    /**
     * Repeats an action while this menu is on screen, then redraws whatever changed.
     */
    public Timer every(int ticks, Runnable action) {
        Objects.requireNonNull(action, "action");
        return timer(ticks, () -> {
            action.run();
            refresh();
        });
    }

    public Timer refreshEvery(int ticks) {
        return timer(ticks, this::refresh);
    }

    /**
     * Runs the action once, or not at all if this menu is off the screen by then.
     */
    public Subscription after(int ticks, Runnable action) {
        Objects.requireNonNull(action, "action");
        return menus().scheduler().later(ticks, () -> {
            if (isOpen()) {
                menus().guard("run a delayed action in " + this, action);
            }
        });
    }

    /**
     * Asks every item for its current look and sends the ones that differ. Safe to call from any thread.
     */
    public void refresh() {
        onMainThread(() -> {
            hooks.refreshed();
            renderer.invalidateAll();
        });
    }

    /**
     * Shows what has changed so far at once. Otherwise that happens a tick later, together with other changes.
     */
    public void flush() {
        requireMainThread();
        renderer.flush();
    }

    /**
     * Runs before every {@link #refresh()}, including those of {@link #every} and {@link #refreshEvery}.
     */
    public void onRefresh(Runnable action) {
        hooks.onRefresh(action);
    }

    public void reveal(Reveal reveal) {
        Iterator<List<Integer>> steps = reveal.steps(width(), height()).iterator();
        revealing = true;
        for (int slot = 0; slot < windowSize; slot++) {
            renderer.conceal(slot, true);
        }
        Timer[] timer = new Timer[1];
        timer[0] = timer(reveal.interval(), () -> {
            for (int cell : steps.next()) {
                if (hasSlot(cell)) {
                    renderer.conceal(slotAt(cell), false);
                }
            }
            if (reveal.sound() != null) {
                Location ear = viewer().getEyeLocation();
                viewer().playSound(ear, reveal.sound(), 1, 1);
            }
            if (!steps.hasNext()) {
                timer[0].cancel();
                revealing = false;
            }
        });
    }

    public void onOpen(Consumer<Player> action) {
        hooks.onOpen(action);
    }

    /**
     * Runs when the player comes back from another menu, which is given to the action.
     */
    public void onResume(Consumer<MenuView> action) {
        hooks.onResume(action);
    }

    /**
     * Runs once, when the player has left this menu for good: not while a menu opened from here is still showing.
     */
    public void onClose(Consumer<Player> action) {
        hooks.onClose(action);
    }

    /**
     * Call this in the layout to keep the menu from opening.
     */
    public void cancel() {
        if (confirmed) {
            throw new IllegalStateException("It is too late to keep this menu from opening");
        }
        cancelled = true;
    }

    /**
     * When false, the menu comes back if the player closes it. {@link #close()} still closes it.
     */
    public void closeable(boolean closeable) {
        onEscape = closeable ? null : this::reopen;
    }

    /**
     * Makes the escape key lead back to the previous menu.
     */
    public void backOnEscape() {
        onEscape = this::back;
    }

    /**
     * Closes this menu as soon as the condition holds, such as when the block behind it is gone.
     */
    public void closeWhen(BooleanSupplier condition) {
        Objects.requireNonNull(condition, "condition");
        timer(1, () -> {
            if (condition.getAsBoolean()) {
                close();
            }
        });
    }

    public void open(Menu next) {
        Objects.requireNonNull(next, "next");
        session.leave(this, () -> session.open(next, this));
    }

    /**
     * Opens a menu instead of this one, so that going back from it skips this one.
     */
    public void replaceWith(Menu next) {
        Objects.requireNonNull(next, "next");
        session.leave(this, () -> session.open(next, previous));
    }

    /**
     * Returns to the previous menu, or to the definition's parent, or closes when there is neither.
     */
    public void back() {
        if (previous != null) {
            session.leave(this, () -> session.show(previous));
        } else if (menu.parent() != null) {
            replaceWith(menu.parent());
        } else {
            close();
        }
    }

    public boolean canBack() {
        return previous != null || menu.parent() != null;
    }

    /**
     * Closes the menu once the current click is over. Clicks still on their way from the player are ignored.
     */
    public void close() {
        session.leave(this, session::end);
    }

    /**
     * Shows this menu again with another number of rows. The layout runs once more, in a new view; for the player it is
     * the same menu, so no open or close action runs. Does nothing when the menu already has that many.
     */
    public void rows(int rows) {
        menu.window().slots(rows);
        if (rows != this.rows) {
            session.leave(this, () -> session.resize(this, rows));
        }
    }

    /**
     * Asks for text, then returns here. Nothing happens to the menu if the player cancels.
     */
    public void prompt(Prompt prompt, BiConsumer<Player, String> onAnswer) {
        Objects.requireNonNull(onAnswer, "onAnswer");
        prompt(Collections.singletonList(prompt), (player, answers) -> onAnswer.accept(player, answers.get(0)));
    }

    /**
     * Asks several questions in a row. Cancelling any of them cancels all.
     */
    public void prompt(List<Prompt> prompts, BiConsumer<Player, List<String>> onAnswers) {
        Objects.requireNonNull(onAnswers, "onAnswers");
        List<Prompt> questions = new ArrayList<>(prompts);
        session.leave(this, () -> session.prompt(questions, onAnswers));
    }

    /**
     * Asks for text and does what the replies say, in order. When none of them leads anywhere, the menu comes back.
     */
    public void prompt(Prompt prompt, Function<String, List<Reply>> onAnswer) {
        Objects.requireNonNull(onAnswer, "onAnswer");
        prompt(prompt, (player, answer) -> Reply.run(onAnswer.apply(answer), this, text -> prompt(prompt.initial(text), onAnswer)));
    }

    public Button back(int x, int y) {
        return back(x, y, Item.head(BACK_ICON, text(Translations.BACK)));
    }

    public Button back(int x, int y, Item item) {
        return button(x, y, item, player -> back());
    }

    /**
     * Sees every click on a slot first, also on the player's own inventory. Then come {@link #onMenuClick} or
     * {@link #onPlayerInventoryClick}, the panes around the slot, and at last the slot itself.
     */
    @Override
    public void onClick(BiConsumer<Player, Click> action) {
        clicks.onAnywhere(Objects.requireNonNull(action, "action"));
    }

    /**
     * Sees the clicks on the menu's own slots.
     */
    public void onMenuClick(BiConsumer<Player, Click> action) {
        clicks.onMenu(Objects.requireNonNull(action, "action"));
    }

    public void onPlayerInventoryClick(BiConsumer<Player, Click> action) {
        clicks.onPlayerInventory(Objects.requireNonNull(action, "action"));
    }

    public void onOutsideClick(Consumer<Player> action) {
        clicks.onOutside(Objects.requireNonNull(action, "action"));
    }

    public void onDrag(BiConsumer<Player, Drag> action) {
        clicks.onDrag(Objects.requireNonNull(action, "action"));
    }

    public void allow(ClickType... types) {
        clicks.rule(true, types);
    }

    public void deny(ClickType... types) {
        clicks.rule(false, types);
    }

    public void allow(InventoryAction... actions) {
        clicks.rule(true, actions);
    }

    public void deny(InventoryAction... actions) {
        clicks.rule(false, actions);
    }

    /**
     * After an item reacted to a click, every item ignores clicks for this many ticks.
     */
    public void cooldown(int ticks) {
        clicks.cooldown(ticks);
    }

    /**
     * Lets the player move items inside their own inventory. Placing a storage does this too.
     */
    public void unlockPlayerInventory() {
        clicks.unlockPlayerInventory();
    }

    @Override
    public String toString() {
        return "menu " + menu + " of " + viewer().getName();
    }

    MenuView previous() {
        return previous;
    }

    boolean descendsFrom(MenuView ancestor) {
        for (MenuView view = this; view != null; view = view.previous) {
            if (view == ancestor) {
                return true;
            }
        }
        return false;
    }

    Window window() {
        return window;
    }

    int windowSize() {
        return windowSize;
    }

    int slotCount() {
        return windowSize + (coversPlayerInventory() ? PlayerSlot.COUNT : 0);
    }

    /**
     * True for slots that show the player's real inventory.
     */
    boolean isPlayerSlot(int slot) {
        return slot >= windowSize && !coversPlayerInventory();
    }

    boolean coversPlayerInventory() {
        return menu.coversPlayerInventory();
    }

    ClickRouter clicks() {
        return clicks;
    }

    List<BiConsumer<Player, Click>> paneHandlersAt(int slot) {
        List<BiConsumer<Player, Click>> handlers = new ArrayList<>();
        layers.stream().filter(layer -> layer.covers(slot)).reduce((lower, upper) -> upper)
                .ifPresent(layer -> layer.collectHandlers(slot, handlers));
        return handlers;
    }

    Element visibleAt(int slot) {
        return renderer.visibleAt(slot);
    }

    boolean isCancelled() {
        return cancelled;
    }

    void confirm() {
        confirmed = true;
    }

    boolean wasShown() {
        return opened;
    }

    boolean isLive() {
        return live;
    }

    boolean ignoresInput() {
        return revealing || session.isLeaving() || !session.isActive(this);
    }

    Runnable onEscape() {
        return onEscape;
    }

    Timer timer(int ticks, Runnable action) {
        requireMainThread();
        Timer timer = new Timer(ticks, action);
        timers.add(timer);
        if (live) {
            menus().ticking(this, true);
        }
        return timer;
    }

    void tick() {
        for (Timer timer : new ArrayList<>(timers)) {
            if (live && timer.countTick() && !menus().guard("update " + this, timer::run)) {
                timer.cancel();
            }
        }
        timers.removeIf(Timer::isCancelled);
        if (timers.isEmpty()) {
            menus().ticking(this, false);
        }
    }

    <A extends Attachment> A attach(A attachment) {
        attachments.add(attachment);
        if (live) {
            attachment.start();
        }
        return attachment;
    }

    /**
     * Takes the place of a view of the same menu, whose close actions will not run.
     */
    void continueFrom(MenuView replaced) {
        opened = true;
        confirmed = true;
        replaced.finished = true;
    }

    void wake() {
        live = true;
        attachments.forEach(Attachment::start);
        renderer.start();
        if (!timers.isEmpty()) {
            menus().ticking(this, true);
        }
    }

    void sleep() {
        if (!live) {
            return;
        }
        live = false;
        attachments.forEach(Attachment::stop);
        renderer.stop();
        menus().ticking(this, false);
        window.closed();
    }

    void shown(MenuView left) {
        if (!opened) {
            opened = true;
            confirmed = true;
            hooks.opened();
            menus().announceOpened(this);
        } else if (left != this) {
            hooks.resumed(left);
        }
    }

    void finish() {
        sleep();
        if (finished || !opened) {
            return;
        }
        finished = true;
        hooks.closed();
        menus().announceClosed(this);
    }

    int currentPass() {
        return renderer.currentPass();
    }

    void invalidate(Element element) {
        onMainThread(() -> renderer.invalidate(element.slot()));
    }

    /**
     * The client shows the effect of a click before the server hears of it. The server corrects a click it cancels, not
     * always completely, and that correction also undoes later clicks on the client which the server then allows.
     */
    void answer(boolean corrected, boolean incompletely) {
        boolean correcting = System.nanoTime() - correctedAt < CORRECTION_NANOS;
        if (corrected ? incompletely : correcting) {
            renderer.resend();
        }
        if (corrected || correcting) {
            correctedAt = System.nanoTime();
        }
    }

    void rearranged() {
        renderer.rearrange();
    }

    void onMainThread(Runnable action) {
        if (menus().scheduler().isMainThread()) {
            action.run();
        } else {
            menus().scheduler().soon(action);
        }
    }

    void requireMainThread() {
        if (!menus().scheduler().isMainThread()) {
            throw new IllegalStateException("Change menus on the main thread; only states and refresh() may be used elsewhere");
        }
    }

    private void reopen() {
        session.leave(this, () -> session.show(this));
    }

    private int cell(WindowSlot slot) {
        if (slot.window() != menu.window()) {
            throw new IllegalArgumentException(slot + " belongs to a " + slot.window() + ", not to a " + menu.window());
        }
        return slot.cell();
    }

    private static int gridRows(Menu menu, int rows) {
        return rows + (coversGrid(menu) ? PLAYER_ROWS : 0);
    }

    private static int[] gridSlots(Menu menu, int rows) {
        int[] slots = menu.window().slots(rows);
        if (!coversGrid(menu)) {
            return slots;
        }
        int[] extended = Arrays.copyOf(slots, slots.length + PlayerSlot.COUNT);
        for (int slot = slots.length; slot < extended.length; slot++) {
            extended[slot] = slot;
        }
        return extended;
    }

    private static boolean coversGrid(Menu menu) {
        return menu.coversPlayerInventory() && menu.window().columns() == PLAYER_COLUMNS;
    }

    /**
     * Receives the potion effect ids a player picked in a beacon; 0 means none.
     */
    @FunctionalInterface
    public interface EffectHandler {

        void chosen(Player player, int primary, int secondary);
    }

    private final class Input implements WindowInput {

        @Override
        public void renamed(String text) {
            typedText.set(text == null ? "" : text);
            flush();
        }

        @Override
        public void tradeSelected(int index) {
            if (!ignoresInput()) {
                hooks.tradeSelected(index);
            }
        }

        @Override
        public void effectsChosen(int primary, int secondary) {
            refresh();
            if (!ignoresInput()) {
                hooks.effectsChosen(primary, secondary);
            }
        }
    }
}
