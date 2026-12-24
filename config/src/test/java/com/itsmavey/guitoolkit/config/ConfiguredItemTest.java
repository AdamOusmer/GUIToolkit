package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import com.itsmavey.guitoolkit.testing.TestServer;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.event.inventory.ClickType;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ConfiguredItemTest {

    private static final int SLOT = 2;

    @Rule
    public final MenuFolder folder = new MenuFolder();

    private final TestMenus toolkit = folder.toolkit;
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void theFirstVisibleAlternativeIsDrawnAndClicked() {
        folder.withItem(
                "- { material: BARRIER, show: ['permission: shop.closed'], click: { any: ['message: closed'] } }",
                "- { material: EMERALD, click: { any: ['message: open'] } }");
        open();
        assertEquals(Material.EMERALD, player.window().material(SLOT));

        player.permit("shop.closed");
        toolkit.view(player).refresh();
        toolkit.scheduler().tick();
        assertEquals(Material.BARRIER, player.window().material(SLOT));

        toolkit.click(player, SLOT);
        assertEquals(Collections.singletonList("closed"), player.messages());
    }

    @Test
    public void aClickNeverRunsAnAlternativeThePlayerHasNotSeen() {
        AtomicInteger stock = new AtomicInteger(1);
        folder.extensions.requirements().register("in-stock", settings -> context -> stock.get() > 0);
        folder.withItem(
                "- { material: EMERALD, show: [in-stock], click: { any: ['message: bought'] } }",
                "- { material: BARRIER, click: { any: ['message: sold out'] } }");
        open();
        stock.set(0);

        toolkit.click(player, SLOT);
        assertTrue(player.messages().isEmpty());
        assertEquals(Material.BARRIER, player.window().material(SLOT));

        toolkit.click(player, SLOT);
        assertEquals(Collections.singletonList("sold out"), player.messages());
    }

    @Test
    public void anExactClickTypeWinsOverAny() {
        folder.withItem("material: STONE",
                "click: { any: ['message: any'], shift-left: ['message: shift'], drop: ['message: drop'] }");
        open();

        toolkit.click(player, SLOT, ClickType.LEFT);
        toolkit.click(player, SLOT, ClickType.SHIFT_LEFT);
        toolkit.click(player, SLOT, ClickType.DROP);
        toolkit.click(player, SLOT, ClickType.NUMBER_KEY);

        assertEquals(Arrays.asList("any", "shift", "drop"), player.messages());
    }

    @Test
    public void requirementsDecideBetweenDoAndDenied() {
        folder.withItem("material: STONE", "click:", "  left:",
                "    requires: ['permission: shop.buy']", "    do: ['message: &aBought']", "    denied: ['message: &cNo']");
        open();

        toolkit.click(player, SLOT);
        player.permit("shop.buy");
        toolkit.click(player, SLOT);

        assertEquals(Arrays.asList("§cNo", "§aBought"), player.messages());
    }

    @Test
    public void actionsMayBeWrittenInEveryShortForm() {
        folder.withItem("material: STONE", "click:", "  any:",
                "    - 'message: quoted: text'",
                "    - message: unquoted",
                "    - { type: message, value: long }",
                "    - refresh");
        open();

        toolkit.click(player, SLOT);

        assertEquals(Arrays.asList("quoted: text", "unquoted", "long"), player.messages());
    }

    @Test
    public void stopSkipsTheRestEvenFromOtherwise() {
        folder.withItem("material: STONE", "click:", "  any:",
                "    - { type: message, value: never, chance: 0, otherwise: ['message: unlucky', stop, 'message: skipped'] }",
                "    - message: skipped too");
        open();

        toolkit.click(player, SLOT);

        assertEquals(Collections.singletonList("unlucky"), player.messages());
    }

    @Test
    public void aFailingActionStopsItsListAndIsReported() {
        folder.extensions.actions().register("explode", settings -> context -> {
            throw new IllegalStateException("boom");
        });
        folder.withItem("material: STONE", "click: { any: [explode, 'message: skipped'] }");
        open();

        toolkit.click(player, SLOT);

        assertTrue(player.messages().isEmpty());
        assertEquals(1, toolkit.problems().size());
        assertEquals("Item", player.window().title());
    }

    @Test
    public void aDelayedActionRunsLaterAndNotAfterClosing() {
        folder.withItem("material: STONE", "click: { any: [{ type: message, value: later, delay: 5 }, 'message: now'] }");
        open();

        toolkit.click(player, SLOT);
        toolkit.scheduler().ticks(5);
        assertEquals(Arrays.asList("now", "later"), player.messages());

        toolkit.click(player, SLOT);
        player.close();
        toolkit.scheduler().ticks(5);
        assertEquals(Arrays.asList("now", "later", "now"), player.messages());
    }

    @Test
    public void commandsKeepTheirAmpersands() {
        folder.withItem("material: STONE", "click:", "  any:",
                "    - 'command: say &aHi {player}'", "    - 'console: give {player} &a'", "    - 'sound: click'");
        open();

        toolkit.click(player, SLOT);

        assertEquals(Collections.singletonList("say &aHi Alex"), player.commands());
        assertEquals(Collections.singletonList("give Alex &a"), TestServer.consoleCommands());
        assertEquals(Collections.singletonList(Sound.CLICK), player.sounds());
    }

    @Test
    public void requirementsCanBeNegatedAndGrouped() {
        folder.withItem("material: STONE", "show:",
                "  - { type: permission, value: banned, not: true }",
                "  - { minimum: 2, of: ['permission: a', 'permission: b', 'permission: c'] }");
        player.permit("a");
        open();
        assertEquals(Material.AIR, player.window().material(SLOT));

        player.permit("c");
        open();
        assertEquals(Material.STONE, player.window().material(SLOT));

        player.permit("banned");
        open();
        assertEquals(Material.AIR, player.window().material(SLOT));
    }

    @Test
    public void requirementsCompareTextsAndNumbers() {
        folder.extensions.placeholders().register("balance", argument -> context -> "100.5");
        folder.withItem(
                "- { material: GOLD_INGOT, show: [{ type: at-least, value: '{balance}', amount: 101 }] }",
                "- { material: IRON_INGOT, show: [{ type: equals, left: '{player}', right: Steve }] }",
                "- { material: DIRT, show: [{ type: at-least, value: '{balance}', amount: 100 }] }");
        open();

        assertEquals(Material.DIRT, player.window().material(SLOT));
    }

    @Test
    public void ownPlaceholdersGetTheirArgument() {
        folder.extensions.placeholders().register("top", argument -> {
            int place = Integer.parseInt(argument);
            return context -> "#" + place + " " + context.player().getName();
        });
        folder.withItem("material: STONE", "name: '&a{top: 3} {{{player}'");
        open();

        assertEquals("§a#3 Alex {Alex", player.window().name(SLOT));
    }

    @Test
    public void aPlaceholderWithoutATextStaysAsItWasWritten() {
        folder.extensions.placeholders().register("balance", argument -> context -> null);
        folder.withItem("material: STONE", "name: '&a{balance}'");
        open();

        assertEquals("§a{balance}", player.window().name(SLOT));
    }

    @Test
    public void aPlaceholderArgumentIsCheckedWhenLoading() {
        folder.extensions.placeholders().register("top", argument -> {
            Integer.parseInt(argument);
            return context -> "";
        });
        folder.withItem("material: STONE", "name: '{top: three}'");
        try {
            folder.load();
            fail("three was accepted");
        } catch (MenuConfigException e) {
            assertEquals("items.x.name", e.path());
        }
    }

    @Test
    public void translatedTextsFollowThePlayersLanguage() {
        toolkit.menus().language(Translations.english().with("fr", "shop.name", "&6Boutique"), viewer -> "fr");
        folder.withItem("material: STONE", "name: '{text: shop.name}'");
        open();

        assertEquals("§6Boutique", player.window().name(SLOT));
    }

    @Test
    public void onlyItemsWithPlaceholdersAreMadeAnew() {
        folder.withItem("- { material: STONE, name: Fixed }");
        ItemTemplate fixed = template("material: STONE", "name: Fixed");
        ItemTemplate live = template("material: STONE", "name: '{player}'");
        MenuContext context = new MenuContext(folder.load(), player.handle(), null, Collections.emptyMap());

        assertSame(fixed.item(context), fixed.item(context));
        assertEquals("Alex", ChatColor.stripColor(live.item(context).name().orElse("")));
    }

    @Test
    public void anItemRefreshesAtItsOwnPace() {
        AtomicInteger seconds = new AtomicInteger();
        folder.extensions.placeholders().register("clock", argument -> context -> String.valueOf(seconds.get()));
        folder.withItem("material: STONE", "name: '&f{clock}'", "refresh: 20");
        open();
        seconds.set(1);

        toolkit.scheduler().ticks(19);
        assertEquals("§f0", player.window().name(SLOT));

        toolkit.scheduler().ticks(2);
        assertEquals("§f1", player.window().name(SLOT));
    }

    @Test
    public void anItemWithoutAClickDoesNotStartTheCooldown() {
        folder.with("menus/item.yml", "title: Item", "type: hopper", "click-cooldown: 100", "layout: ['x y  ']", "items:",
                "  x: { material: GLASS, click: { right: ['message: right'] } }",
                "  y: { material: STONE, click: { any: ['message: clicked'] } }");
        open();

        toolkit.click(player, 0);
        toolkit.click(player, SLOT);
        toolkit.click(player, SLOT);

        assertEquals(Collections.singletonList("clicked"), player.messages());
    }

    private ItemTemplate template(String... lines) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (String line : lines) {
            String[] parts = line.split(": ", 2);
            values.put(parts[0], parts[1].replace("'", ""));
        }
        return new ItemTemplate(new Settings(new Loading(folder.extensions), "test", "", values));
    }

    private void open() {
        folder.load().open(player.handle(), "item");
        toolkit.scheduler().settle();
    }

    @Test
    public void onlyAnItemWithPlaceholdersRefreshesByItself() {
        AtomicInteger seconds = new AtomicInteger();
        folder.extensions.placeholders().register("clock", argument -> context -> String.valueOf(seconds.get()));
        folder.with("menus/item.yml", "title: Item", "type: hopper", "refresh: 0", "layout: ['x y  ']", "items:",
                "  x: { material: GLASS, name: '&f{clock}', refresh: 0 }",
                "  y: { material: STONE, name: '&f{clock}' }");
        open();
        seconds.set(1);

        toolkit.scheduler().ticks(21);

        assertEquals("§f0", player.window().name(0));
        assertEquals("§f1", player.window().name(SLOT));
    }

    @Test
    public void aMenuChecksWhatThePlayerMaySeeEveryFiveSeconds() {
        folder.withItem("material: STONE", "show: 'permission: vip'");
        open();
        assertEquals(Material.AIR, player.window().material(SLOT));
        player.permit("vip");

        toolkit.scheduler().ticks(98);
        assertEquals(Material.AIR, player.window().material(SLOT));

        toolkit.scheduler().ticks(4);
        assertEquals(Material.STONE, player.window().material(SLOT));
    }

    @Test
    public void pluginsAddTheirOwnKindsOfItems() {
        folder.extensions.items().register("trophy", settings -> Item.of(Material.GOLD_INGOT).amount(settings.integer("value")));
        folder.withItem("item: { type: trophy, value: 3 }", "name: '&6Trophy'");

        open();

        assertEquals(Material.GOLD_INGOT, player.window().material(SLOT));
        assertEquals(3, player.window().item(SLOT).getAmount());
        assertEquals("§6Trophy", player.window().name(SLOT));
    }

    @Test
    public void aBookActionShowsItsPages() {
        folder.withItem("material: BOOK", "click: { any: [{ type: book, pages: ['&1Hello {player}', 'Two'] }] }");
        open();

        toolkit.click(player, SLOT);

        assertEquals(Arrays.asList("§1Hello Alex", "Two"), player.book());
    }
}
