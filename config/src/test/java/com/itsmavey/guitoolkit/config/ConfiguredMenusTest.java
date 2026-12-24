package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ConfiguredMenusTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    private final TestMenus toolkit = folder.toolkit;
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void showsTheLayoutInTheRightWindow() {
        folder.with("menus/shop.yml",
                "title: '&6Shop of {player}'",
                "layout:",
                "  - '#########'",
                "  - '#   d   #'",
                "items:",
                "  '#': { material: 'STAINED_GLASS_PANE:15', name: ' ' }",
                "  d: { material: DIAMOND, name: '&bDiamond', lore: ['&7One', '', '&7Three'] }");

        open(folder.load(), "shop");

        assertEquals("§6Shop of Alex", player.window().title());
        assertEquals(Material.STAINED_GLASS_PANE, player.window().material(0));
        assertEquals(Material.DIAMOND, player.window().material(13));
        assertEquals("§bDiamond", player.window().name(13));
        assertEquals(Material.AIR, player.window().material(10));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void aDotIsAnOrdinaryItemCharacter() {
        folder.with("menus/dots.yml", "title: Dots", "type: hopper", "layout: ['..x..']",
                "items: { '.': { material: STONE }, x: { material: DIRT } }");

        open(folder.load(), "dots");

        assertEquals(Material.STONE, player.window().material(0));
        assertEquals(Material.DIRT, player.window().material(2));
    }

    @Test
    public void menusShareAPatternAndReplaceItsItems() {
        folder.with("patterns/frame.yml", "layout: ['# c #']",
                "items: { '#': { material: GLASS }, c: { material: STONE } }");
        folder.with("menus/plain.yml", "title: Plain", "type: hopper", "pattern: frame");
        folder.with("menus/changed.yml", "title: Changed", "type: hopper", "pattern: frame", "items: { c: { material: DIAMOND } }");
        ConfiguredMenus configured = folder.load();

        open(configured, "plain");
        assertEquals(Material.STONE, player.window().material(2));

        open(configured, "changed");
        assertEquals(Material.DIAMOND, player.window().material(2));
        assertEquals(Material.GLASS, player.window().material(0));
    }

    @Test
    public void onlyPlayersWhoMeetTheRequirementsCanOpenAMenu() {
        folder.with("menus/vip.yml", "title: Vip", "type: hopper", "layout: ['     ']", "requires: ['permission: vip']");
        ConfiguredMenus configured = folder.load();

        open(configured, "vip");
        assertNull(player.window());

        player.permit("vip");
        open(configured, "vip");
        assertEquals("Vip", player.window().title());
    }

    @Test
    public void openAndCloseActionsRun() {
        folder.with("menus/hello.yml", "title: Hello", "type: hopper", "layout: ['     ']",
                "open: ['message: &aHello']", "close: ['message: &cBye']");
        open(folder.load(), "hello");
        assertEquals(Collections.singletonList("§aHello"), player.messages());

        player.close();
        toolkit.scheduler().settle();

        assertEquals(Arrays.asList("§aHello", "§cBye"), player.messages());
    }

    @Test
    public void aDelayedCloseActionStillRuns() {
        folder.with("menus/late.yml", "title: Late", "type: hopper", "layout: ['     ']",
                "close: [{ type: message, value: Bye, delay: 5 }]");
        open(folder.load(), "late");

        player.close();
        toolkit.scheduler().ticks(5);

        assertEquals(Collections.singletonList("Bye"), player.messages());
    }

    @Test
    public void oneMenuOpensAnotherAndComesBack() {
        folder.with("menus/first.yml", "title: First", "type: hopper", "layout: ['x    ']",
                "items: { x: { material: STONE, click: { any: ['open: second'] } } }");
        folder.with("menus/second.yml", "title: Second", "type: hopper", "layout: ['x    ']",
                "items: { x: { material: STONE, click: { any: [back] } } }");
        open(folder.load(), "first");
        MenuView first = toolkit.view(player);

        toolkit.click(player, 0);
        assertEquals("Second", player.window().title());

        toolkit.click(player, 0);
        assertSame(first, toolkit.view(player));
    }

    @Test
    public void argumentsReachTheOpenedMenu() {
        folder.with("menus/list.yml", "title: List", "type: hopper", "layout: ['x    ']",
                "items: { x: { material: STONE, click: { any: [{ type: open, value: detail, arguments: ['{player}', 5] }] } } }");
        folder.with("menus/detail.yml", "title: '{argument: who} has {argument: amount}'", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: who, type: player }, { name: amount, type: number }]");
        open(folder.load(), "list");

        toolkit.click(player, 0);

        assertEquals("Alex has 5", player.window().title());
    }

    @Test
    public void colourCodesInArgumentsStayAsTheyWereTyped() {
        folder.with("menus/note.yml", "title: Note", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: note, type: text }]", "open: ['message: &6{argument: note}']");

        open(folder.load(), "note", "&4red");

        assertEquals(Collections.singletonList("§6&4red"), player.messages());
    }

    @Test
    public void wrongArgumentsAreExplainedAndOpenNothing() {
        folder.with("menus/give.yml", "title: Give", "type: hopper", "layout: ['     ']", "arguments:",
                "  - { name: who, type: player }",
                "  - { name: amount, type: number, minimum: 1, maximum: 64 }",
                "  - { name: mode, type: choice, choices: [fast, slow] }");
        ConfiguredMenus configured = folder.load();

        assertRejected(configured, "This menu needs: who, amount, mode");
        assertRejected(configured, "who: Bob is not online", "Bob", "5", "fast");
        assertRejected(configured, "amount: many is not a number", "Alex", "many", "fast");
        assertRejected(configured, "amount: 65 is out of range", "Alex", "65", "fast");
        assertRejected(configured, "amount: NaN is out of range", "Alex", "NaN", "fast");
        assertRejected(configured, "mode: later is not one of fast, slow", "Alex", "5", "later");
        assertNull(player.window());
    }

    @Test
    public void anUnknownMenuIsRejected() {
        try {
            folder.load().open(player.handle(), "ghost");
            fail("ghost opened");
        } catch (IllegalArgumentException e) {
            assertEquals("There is no menu named ghost", e.getMessage());
        }
    }

    @Test
    public void reloadingReadsTheFilesAgain() {
        folder.withItem("material: STONE");
        ConfiguredMenus configured = folder.load();
        folder.withItem("material: DIAMOND").with("menus/new.yml", "title: New", "type: hopper", "layout: ['     ']");

        configured.reload();
        open(configured, "item");

        assertEquals(Material.DIAMOND, player.window().material(2));
        assertEquals(new HashSet<>(Arrays.asList("item", "new")), configured.ids());
    }

    @Test
    public void aMistakeKeepsTheMenusThatWereLoaded() {
        folder.withItem("material: STONE");
        ConfiguredMenus configured = folder.load();
        folder.withItem("material: DIAMOMD");

        try {
            configured.reload();
            fail("the mistake was accepted");
        } catch (MenuConfigException e) {
            assertEquals("menus/item.yml", e.file());
            assertEquals("items.x.material", e.path());
        }
        open(configured, "item");

        assertEquals(Material.STONE, player.window().material(2));
    }

    @Test
    public void everyOpeningGetsItsOwnMenu() {
        folder.withItem("material: STONE");
        ConfiguredMenus configured = folder.load();

        assertNotSame(configured.menu("item"), configured.menu("item"));
    }

    private void assertRejected(ConfiguredMenus configured, String message, String... arguments) {
        try {
            configured.menu("give", arguments);
            fail("accepted " + Arrays.toString(arguments));
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }
    }

    private void open(ConfiguredMenus configured, String id, String... arguments) {
        configured.open(player.handle(), id, arguments);
        toolkit.scheduler().settle();
    }
}
