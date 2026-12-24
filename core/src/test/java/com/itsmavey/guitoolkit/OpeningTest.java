package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class OpeningTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void showsTheLayout() {
        Menu menu = Menu.chest(3, "&6Shop", view -> view.item(4, 1, Item.of(Material.DIAMOND, "&bDiamond")));

        toolkit.open(player, menu);

        assertEquals("§6Shop", player.window().title());
        assertEquals(Material.DIAMOND, player.window().material(13));
        assertEquals("§bDiamond", player.window().name(13));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void goesBackToTheSameView() {
        List<String> events = new ArrayList<>();
        Menu child = Menu.chest(1, "Child", view -> {
            view.back(0, 0);
            view.onClose(closing -> events.add("child closed"));
        });
        Menu parent = Menu.chest(1, "Parent", view -> {
            view.button(0, 0, Item.of(Material.STONE), clicking -> view.open(child));
            view.onOpen(opening -> events.add("parent opened"));
            view.onResume(from -> events.add("parent resumed"));
            view.onClose(closing -> events.add("parent closed"));
        });

        MenuView first = toolkit.open(player, parent);
        toolkit.click(player, 0);
        assertEquals("Child", player.window().title());
        toolkit.click(player, 0);

        assertEquals(first, toolkit.view(player));
        toolkit.escape(player);
        assertNull(toolkit.view(player));
        assertEquals(Arrays.asList("parent opened", "child closed", "parent resumed", "parent closed"), events);
    }

    @Test
    public void aBookReplacesTheMenu() {
        List<String> events = new ArrayList<>();
        toolkit.open(player, Menu.chest(1, "Rules", view -> view.onClose(closing -> events.add("closed"))));

        toolkit.menus().showBook(player.handle(), Arrays.asList("&cNo griefing", "Be kind"));
        toolkit.scheduler().settle();

        assertNull(player.window());
        assertEquals(Arrays.asList("§cNo griefing", "Be kind"), player.book());
        assertEquals(Arrays.asList("closed"), events);
    }

    @Test
    public void aPlayerFromBeforeARejoinStandsForWhoeverIsOnlineNow() {
        toolkit.quit(player);
        TestPlayer back = toolkit.player("Alex");

        toolkit.menus().open(player.handle(), Menu.chest(1, "Loaded late", view -> { }));
        toolkit.scheduler().settle();

        assertSame(back.handle(), toolkit.view(back).viewer());
    }

    @Test
    public void aMenuOpenedWhileThePlayerQuitsIsForgottenWhenTheyComeBack() {
        Menu menu = Menu.chest(1, "Menu", view -> { });
        MenuView asking = toolkit.open(player, Menu.chest(1, "Asking", view -> view.onClose(closing -> toolkit.menus().open(closing, menu))));
        asking.prompt(Prompt.chat("Name?"), (answering, answer) -> { });
        toolkit.scheduler().settle();
        toolkit.quit(player);
        TestPlayer back = toolkit.player("Alex");

        toolkit.open(back, menu);

        assertSame(back.handle(), toolkit.view(back).viewer());
    }
}
