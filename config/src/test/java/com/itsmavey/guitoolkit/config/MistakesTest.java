package com.itsmavey.guitoolkit.config;

import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class MistakesTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    @Test
    public void menuKeys() {
        assertMistake("title: is missing", "layout: ['     ']", "type: hopper");
        assertMistake("type: expected chest, hopper, dispenser or dropper, got oven", "title: A", "type: oven", "layout: ['     ']");
        assertMistake("titel: unknown key", "title: A", "titel: A", "type: hopper", "layout: ['     ']");
        assertMistake("refresh: must be between 0 and 2147483647, got -1", "title: A", "type: hopper", "layout: ['     ']", "refresh: -1");
        assertMistake("refresh: expected a whole number, got 1.5", "title: A", "type: hopper", "layout: ['     ']", "refresh: 1.5");
        assertMistake("refresh: expected a number, got soon", "title: A", "type: hopper", "layout: ['     ']", "refresh: soon");
    }

    @Test
    public void layouts() {
        assertMistake("layout: needs at least one row", "title: A", "type: hopper");
        assertMistake("layout: a row needs 5 characters: \"  x\"", "title: A", "type: hopper", "layout: ['  x']");
        assertMistake("layout: A hopper needs exactly 1 rows, got 2", "title: A", "type: hopper", "layout: ['     ', '     ']");
        assertMistake("items: nothing is defined for x", "title: A", "type: hopper", "layout: ['x    ']");
        assertMistake("items: the layout does not use x",
                "title: A", "type: hopper", "layout: ['     ']", "items: { x: { material: STONE } }");
        assertMistake("items.xy: an item needs exactly one character", "title: A", "type: hopper", "layout: ['     ']",
                "items: { xy: { material: STONE } }");
        assertMistake("pattern: there is no pattern named frame", "title: A", "type: hopper", "pattern: frame");
    }

    @Test
    public void aPatternThatDoesNotFitIsNamedAsTheSource() {
        folder.with("patterns/frame.yml", "layout: ['     ', '     ']");
        assertMistake("pattern: A hopper needs exactly 1 rows, got 2", "title: A", "type: hopper", "pattern: frame");
    }

    @Test
    public void items() {
        assertItemMistake("material: is missing", "name: A");
        assertItemMistake("material: unknown material DIAMOMD", "material: DIAMOMD");
        assertItemMistake("colour: unknown key", "material: STONE", "colour: RED");
        assertItemMistake("amount: amount must be between 1 and 64, got 65", "material: STONE", "amount: 65");
        assertItemMistake("enchantments.SHARP: unknown enchantment", "material: STONE", "enchantments: { SHARP: 1 }");
        assertItemMistake("flags: unknown ItemFlag HIDE", "material: STONE", "flags: [HIDE]");
        assertItemMistake("banner: STONE cannot have this", "material: STONE", "banner: { base: RED }");
        assertItemMistake("skull: Not a player or a head texture: not a skull", "material: 'SKULL_ITEM:3'", "skull: not a skull");
        assertItemMistake("skull: Only SKULL_ITEM can have a skull, not STONE", "material: STONE", "skull: Notch");
        assertItemMistake("leather-color: expected a colour like #ff8800, got red", "material: LEATHER_BOOTS", "leather-color: red");
        assertItemMistake("firework-charge.colors: needs at least one colour",
                "material: FIREWORK_CHARGE", "firework-charge: { type: STAR }");
        assertItemMistake("name: unknown placeholder money", "material: STONE", "name: '{money}'");
        assertItemMistake("name: this placeholder is written like {text: some.key}", "material: STONE", "name: '{text}'");
        assertItemMistake("lore: expected text, got {Price=5}; does it need quotes?", "material: STONE", "lore:", "  - Price: 5");
    }

    @Test
    public void actionsAndRequirements() {
        assertItemMistake("click.any[0].type: unknown type teleport", "material: STONE", "click: { any: ['teleport: spawn'] }");
        assertItemMistake("click.any[0].value: is missing", "material: STONE", "click: { any: [message] }");
        assertItemMistake("click.any[0].value: unknown key", "material: STONE", "click: { any: ['close: now'] }");
        assertItemMistake("click.any[0].value: unknown placeholder money", "material: STONE", "click: { any: ['message: {money}'] }");
        assertItemMistake("click.any[0].value: there is no menu named ghost", "material: STONE", "click: { any: ['open: ghost'] }");
        assertItemMistake("click.any[0].value: unknown Sound moo", "material: STONE", "click: { any: ['sound: moo'] }");
        assertItemMistake("click.any[0].chance: must be between 0 and 100, got 101", "material: STONE",
                "click: { any: [{ type: close, chance: 101 }] }");
        assertItemMistake("click.lef: unknown key", "material: STONE", "click: { lef: [close] }");
        assertItemMistake("show[0].type: unknown type rank", "material: STONE", "show: ['rank: vip']");
        assertItemMistake("show.minimum: must be between 1 and 1, got 2", "material: STONE", "show: { minimum: 2, of: ['permission: a'] }");
        assertItemMistake("show.of: needs at least one requirement", "material: STONE", "show: { of: [] }");
    }

    @Test
    public void arguments() {
        assertMistake("arguments[0].type: unknown type colour", "title: A", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: a, type: colour }]");
        assertMistake("arguments[0].choices: unknown key", "title: A", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: a, type: text, choices: [b] }]");
        assertMistake("arguments[0].choices: needs at least one choice", "title: A", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: a, type: choice }]");
        assertMistake("arguments[1].name: another argument has the same name", "title: A", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: a, type: text }, { name: a, type: text }]");
    }

    @Test
    public void brokenYamlNamesTheFile() {
        folder.with("menus/bad.yml", "title: [");
        try {
            folder.load();
            fail("broken YAML was accepted");
        } catch (MenuConfigException e) {
            assertEquals("menus/bad.yml", e.file());
        }
    }

    private void assertItemMistake(String expected, String... item) {
        folder.withItem(item);
        assertMistakeIn("item", "items.x." + expected);
    }

    private void assertMistake(String expected, String... lines) {
        folder.with("menus/menu.yml", lines);
        assertMistakeIn("menu", expected);
    }

    private void assertMistakeIn(String menu, String expected) {
        try {
            folder.load();
            fail("accepted, instead of: " + expected);
        } catch (MenuConfigException e) {
            assertEquals("menus/" + menu + ".yml: " + expected, e.getMessage());
        }
    }

    @Test
    public void contentAndCustomItems() {
        assertItemMistake("content.type: unknown type warps", "content: warps");
        assertItemMistake("content: expected one entry, got 2", "content: [warps, homes]");
        assertItemMistake("item.type: unknown type trophy", "item: trophy");
        assertItemMistake("content.type: the plugin did not set an owner for its menu files", "content: 'method: fill'");

        folder.extensions.owner(this);
        assertItemMistake("content.type: MistakesTest has no method fill(MenuContext, MenuView, char)", "content: 'method: fill'");
    }

    @Test
    public void fieldsOfTheOwner() {
        folder.extensions.owner(this);
        assertMistake("field: MistakesTest has no field shop", "title: A", "type: hopper", "layout: ['     ']", "field: shop");
        assertMistake("field: MistakesTest.folder must be a Menu and not final",
                "title: A", "type: hopper", "layout: ['     ']", "field: folder");
        assertMistake("field: a menu with arguments cannot be kept in a field", "title: A", "type: hopper", "layout: ['     ']",
                "field: shop", "arguments: [{ name: page, type: number }]");
    }

    @Test
    public void aBookNeedsPages() {
        assertItemMistake("click.any[0].pages: needs at least one page", "material: STONE", "click: { any: [book] }");
    }
}
