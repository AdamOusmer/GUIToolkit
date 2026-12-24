package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class TextInputTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void rendersTheGivenItemRegardlessOfTheValue() {
        Menu menu = Menu.chest(1, "Input", view -> view.input(0, 0, Item.of(Material.NAME_TAG, "&eName"), "Steve", (clicker, text) -> { }));

        toolkit.open(player, menu);

        assertEquals("§eName", player.window().name(0));
    }

    @Test
    public void clickOpensThePromptWithTheCurrentValueAsInitialText() {
        Menu menu = Menu.chest(1, "Input", view ->
                view.input(0, 0, Item.of(Material.NAME_TAG), "Steve", (clicker, text) -> { }).ask(Prompt.chat("Type a name")));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(1, toolkit.prompts().asked());
        assertEquals("Steve", toolkit.prompts().current().initial());
    }

    @Test
    public void answeringUpdatesTheValueAndCallsOnSubmit() {
        String[] submitted = new String[1];
        TextInput[] widget = new TextInput[1];
        Menu menu = Menu.chest(1, "Input", view -> widget[0] = view.input(0, 0, Item.of(Material.NAME_TAG), "Steve",
                (clicker, text) -> submitted[0] = text).ask(Prompt.chat("Type a name")));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        toolkit.prompts().answer("Alexandra");
        toolkit.scheduler().settle();

        assertEquals("Alexandra", widget[0].value());
        assertEquals("Alexandra", submitted[0]);
    }

    @Test
    public void cancellingLeavesTheValueUnchanged() {
        String[] submitted = new String[1];
        TextInput[] widget = new TextInput[1];
        Menu menu = Menu.chest(1, "Input", view -> widget[0] = view.input(0, 0, Item.of(Material.NAME_TAG), "Steve",
                (clicker, text) -> submitted[0] = text).ask(Prompt.chat("Type a name")));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        toolkit.prompts().dismiss();
        toolkit.scheduler().settle();

        assertEquals("Steve", widget[0].value());
        assertNull(submitted[0]);
    }

    @Test
    public void valueCanBeSetDirectly() {
        TextInput[] widget = new TextInput[1];
        Menu menu = Menu.chest(1, "Input", view -> widget[0] = view.input(0, 0, Item.of(Material.NAME_TAG), null, (clicker, text) -> { }));

        toolkit.open(player, menu);
        widget[0].value(null);

        assertEquals("", widget[0].value());
        widget[0].value("Notch");
        assertEquals("Notch", widget[0].value());
    }

    @Test
    public void defaultPromptTitleIsTheItemName() {
        Menu menu = Menu.chest(1, "Input", view ->
                view.input(0, 0, Item.of(Material.NAME_TAG, "&aPick a name"), "", (clicker, text) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals("§aPick a name", player.window().title());
    }

    @Test
    public void defaultPromptTitleFallsBackToTheTranslationWhenTheItemHasNoName() {
        Menu menu = Menu.chest(1, "Input", view -> view.input(0, 0, Item.of(Material.NAME_TAG), "", (clicker, text) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(toolkit.menus().text(player.handle(), Translations.PROMPT_TITLE), player.window().title());
    }
}
