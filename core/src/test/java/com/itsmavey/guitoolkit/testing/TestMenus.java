package com.itsmavey.guitoolkit.testing;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.platform.Platform;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * A {@link Menus} without a server. Deferred work is settled after each action, so a test reads like what a player does.
 */
public final class TestMenus {

    private static final WindowType[] WINDOWS = {
            WindowType.CHEST, WindowType.HOPPER, WindowType.DISPENSER, WindowType.DROPPER, WindowType.FURNACE,
            WindowType.BREWING_STAND, WindowType.ENCHANTING_TABLE, WindowType.WORKBENCH, WindowType.ANVIL, WindowType.BEACON,
            WindowType.MERCHANT};

    private final TestScheduler scheduler = new TestScheduler();
    private final TestItems items = new TestItems();
    private final TestPrompts prompts = new TestPrompts();
    private final List<LogRecord> problems = new ArrayList<>();
    private final Map<UUID, TestPlayer> players = new HashMap<>();
    private final Map<String, MutableState<String>> skins = new HashMap<>();
    private final Menus menus;
    private boolean refuseNextWindow;

    public TestMenus() {
        TestServer.install();
        TestServer.reset();
        menus = new Menus(new Platform(scheduler, items, this::skin, (viewer, pages) -> of(viewer).read(pages), logger()));
        for (WindowType type : WINDOWS) {
            menus.register(type, (viewer, spec, input) -> {
                TestWindow window = new TestWindow(of(viewer), spec, input);
                if (refuseNextWindow) {
                    refuseNextWindow = false;
                    window.refuseToOpen();
                }
                return window;
            });
        }
        for (Prompt.Kind kind : new Prompt.Kind[]{Prompt.Kind.CHAT, Prompt.Kind.SIGN, Prompt.Kind.BOOK}) {
            menus.register(kind, prompts);
        }
    }

    public Menus menus() {
        return menus;
    }

    public TestScheduler scheduler() {
        return scheduler;
    }

    public TestItems items() {
        return items;
    }

    public TestPrompts prompts() {
        return prompts;
    }

    /**
     * Everything the menus logged as an error.
     */
    public List<LogRecord> problems() {
        return problems;
    }

    public MutableState<String> skin(String owner) {
        return skins.computeIfAbsent(owner, key -> State.of(null));
    }

    public TestPlayer player(String name) {
        TestPlayer[] created = new TestPlayer[1];
        created[0] = new TestPlayer(name, () -> menus.events().closed(created[0].handle()));
        players.put(created[0].handle().getUniqueId(), created[0]);
        TestServer.join(created[0].handle());
        return created[0];
    }

    public MenuView open(TestPlayer player, Menu menu) {
        menus.open(player.handle(), menu);
        scheduler.settle();
        return view(player);
    }

    /**
     * The menu on the player's screen, or null.
     */
    public MenuView view(TestPlayer player) {
        return menus.viewOf(player.handle()).orElse(null);
    }

    /**
     * Makes the next window fail to open, as when another plugin cancels the open event.
     */
    public void refuseNextWindow() {
        refuseNextWindow = true;
    }

    public boolean click(TestPlayer player, int slot) {
        return click(player, slot, ClickType.LEFT);
    }

    /**
     * Returns true when the menu told the server to cancel the click.
     */
    public boolean click(TestPlayer player, int slot, ClickType type) {
        boolean cancelled = clickWithoutSettling(player, slot, type, -1);
        scheduler.settle();
        return cancelled;
    }

    public boolean numberKey(TestPlayer player, int slot, int hotbarButton) {
        boolean cancelled = clickWithoutSettling(player, slot, ClickType.NUMBER_KEY, hotbarButton);
        scheduler.settle();
        return cancelled;
    }

    /**
     * Clicks without running deferred work, so that several clicks can arrive in the same tick.
     */
    public boolean clickWithoutSettling(TestPlayer player, int slot, ClickType type, int hotbarButton) {
        boolean holding = player.cursor() != null;
        return menus.events().click(player.handle(), slot, type, action(type, holding), hotbarButton);
    }

    /**
     * The three clicks a 1.8 client sends for a fast double click.
     */
    public void doubleClick(TestPlayer player, int slot) {
        click(player, slot, ClickType.LEFT);
        click(player, slot, ClickType.LEFT);
        click(player, slot, ClickType.DOUBLE_CLICK);
    }

    /**
     * Drags the cursor over slots. The cursor is empty while the event runs, as on the server when everything was placed,
     * and is put back afterwards.
     */
    public boolean drag(TestPlayer player, DragType type, Integer... slots) {
        ItemStack held = player.cursor();
        player.cursor(null);
        boolean cancelled = menus.events().drag(player.handle(), new TreeSet<>(Arrays.asList(slots)), type);
        player.cursor(held);
        scheduler.settle();
        return cancelled;
    }

    public void escape(TestPlayer player) {
        player.close();
        scheduler.settle();
    }

    /**
     * The server closes the window of a leaving player before it announces that they quit.
     */
    public void quit(TestPlayer player) {
        player.close();
        menus.events().quit(player.handle());
        player.online(false);
        scheduler.settle();
    }

    /**
     * The server announces a death before it closes the window.
     */
    public void die(TestPlayer player) {
        menus.events().died(player.handle());
        player.close();
        scheduler.settle();
    }

    private TestPlayer of(Player handle) {
        return players.get(handle.getUniqueId());
    }

    private Logger logger() {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {

            @Override
            public void publish(LogRecord record) {
                problems.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return logger;
    }

    private static InventoryAction action(ClickType type, boolean holding) {
        switch (type) {
            case LEFT:
                return holding ? InventoryAction.PLACE_ALL : InventoryAction.PICKUP_ALL;
            case RIGHT:
                return holding ? InventoryAction.PLACE_ONE : InventoryAction.PICKUP_HALF;
            case SHIFT_LEFT:
            case SHIFT_RIGHT:
                return InventoryAction.MOVE_TO_OTHER_INVENTORY;
            case NUMBER_KEY:
                return InventoryAction.HOTBAR_SWAP;
            case DOUBLE_CLICK:
                return InventoryAction.COLLECT_TO_CURSOR;
            case DROP:
                return InventoryAction.DROP_ONE_SLOT;
            case CONTROL_DROP:
                return InventoryAction.DROP_ALL_SLOT;
            default:
                return InventoryAction.NOTHING;
        }
    }
}
