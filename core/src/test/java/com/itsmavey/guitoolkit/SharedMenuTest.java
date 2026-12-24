package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class SharedMenuTest {

    private final TestMenus toolkit = new TestMenus();

    @Test
    public void oneDefinitionOpenedByTwoPlayersHasSeparateWidgetsButSharesAnOuterState() {
        MutableState<Integer> shared = State.of(0);
        List<Button> buttons = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shared", view -> buttons.add(
                view.button(0, 0, () -> Item.of(Material.STONE, "" + shared.get()), p -> shared.update(value -> value + 1))));

        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");
        toolkit.open(alex, menu);
        toolkit.open(bob, menu);

        assertNotSame(buttons.get(0), buttons.get(1));
        assertEquals("§f0", alex.window().name(0));
        assertEquals("§f0", bob.window().name(0));

        toolkit.click(alex, 0);

        assertEquals(1, shared.get().intValue());
        assertEquals("§f1", alex.window().name(0));
        assertEquals("§f1", bob.window().name(0));
    }

    @Test
    public void closingOnePlayersViewLeavesTheOtherPlayerUntouched() {
        Menu menu = Menu.chest(1, "Shared", view -> { });
        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");
        toolkit.open(alex, menu);
        MenuView bobView = toolkit.open(bob, menu);

        toolkit.escape(alex);

        assertNull(toolkit.view(alex));
        assertSame(bobView, toolkit.view(bob));
    }

    @Test
    public void onlyOpenViewsOfTheSameDefinitionAreListed() {
        Menu shop = Menu.chest(1, "Shop", view -> { });
        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");
        toolkit.open(alex, shop);
        MenuView bobView = toolkit.open(bob, shop);
        toolkit.open(toolkit.player("Cleo"), Menu.chest(1, "Bank", view -> { }));

        toolkit.escape(alex);

        assertEquals(Collections.singletonList(bobView), toolkit.menus().viewsOf(shop));
    }

    @Test
    public void aSharedMenuKnowsWhoIsHere() {
        Lobby lobby = new Lobby();
        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");

        toolkit.open(alex, lobby.menu());
        toolkit.open(bob, lobby.menu());
        toolkit.click(alex, 0);
        assertEquals("§f1", bob.window().name(0));
        assertEquals(Arrays.asList(alex.handle(), bob.handle()), lobby.viewers());

        toolkit.escape(alex);
        assertEquals(Collections.singletonList(bob.handle()), lobby.viewers());

        toolkit.escape(bob);
        assertEquals(Arrays.asList("started", "opened Alex", "opened Bob", "closed Alex", "closed Bob", "ended"), lobby.events);
    }

    @Test
    public void oneViewCanChangeWithoutTheOthers() {
        Lobby lobby = new Lobby();
        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");
        toolkit.open(alex, lobby.menu());
        toolkit.open(bob, lobby.menu());

        toolkit.view(alex).title("Only for Alex");
        assertEquals("Lobby", bob.window().title());

        lobby.forEveryone(view -> view.title("For all"));
        assertEquals("For all", alex.window().title());
        assertEquals("For all", bob.window().title());
    }

    @Test
    public void aSharedMenuCanBeResizedAndClosedForEveryone() {
        Lobby lobby = new Lobby();
        TestPlayer alex = toolkit.player("Alex");
        TestPlayer bob = toolkit.player("Bob");
        toolkit.open(alex, lobby.menu());
        toolkit.open(bob, lobby.menu());

        lobby.forEveryone(view -> view.rows(2));
        toolkit.scheduler().settle();
        assertEquals(18, alex.window().spec().size());
        assertEquals(2, lobby.viewers().size());

        lobby.forEveryone(MenuView::close);
        toolkit.scheduler().settle();
        assertNull(alex.window());
        assertNull(bob.window());
        assertTrue(lobby.viewers().isEmpty());
        assertEquals(Arrays.asList("started", "opened Alex", "opened Bob", "closed Alex", "closed Bob", "ended"), lobby.events);
    }

    private static final class Lobby extends SharedMenu {

        private final MutableState<Integer> votes = State.of(0);
        private final List<String> events = new ArrayList<>();

        private Lobby() {
            super(layout -> Menu.chest(1, "Lobby", layout));
        }

        @Override
        protected void started() {
            events.add("started");
        }

        @Override
        protected void render(MenuView view) {
            view.onOpen(player -> events.add("opened " + player.getName()));
            view.button(0, 0, () -> Item.of(Material.PAPER, "&f" + votes.get()), player -> votes.update(count -> count + 1));
        }

        @Override
        protected void closed(Player player) {
            events.add("closed " + player.getName());
        }

        @Override
        protected void ended() {
            events.add("ended");
        }
    }
}
