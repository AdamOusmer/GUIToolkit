package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.spigot.GuiToolkit;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

public class SharingOnTheServerTest extends ServerTest {

    private final List<String> events = new ArrayList<>();

    @Test
    public void aChangedStateSendsOneSlotToEachViewer() {
        MutableState<Integer> votes = State.of(1);
        Menu menu = Menu.chest(6, "Votes", view -> {
            view.fill(Item.of(Material.GLASS));
            view.item(4, 2, () -> Item.of(Material.PAPER).amount(votes.get()));
        });
        RealPlayer bob = server.join("Bob");
        menus.open(bob.bukkit(), menu);
        open(menu);
        client.takeReceived();
        bob.client().takeReceived();

        votes.set(2);
        server.ticks(2);

        assertEquals(Collections.singletonList("PacketPlayOutSetSlot"), client.takeReceived());
        assertEquals(Collections.singletonList("PacketPlayOutSetSlot"), bob.client().takeReceived());
        assertEquals(2, bob.client().slot(22).getAmount());
    }

    @Test
    public void aMenuThatDoesNotChangeSendsNothing() {
        open(Menu.chest(6, "Still", view -> {
            view.fill(Item.of(Material.GLASS));
            view.refreshEvery(1);
        }));
        client.takeReceived();

        server.ticks(20);

        assertEquals(Collections.emptyList(), client.takeReceived());
    }

    @Test
    public void onlyOnePlayerGetsAnItemThatBothTake() {
        Storage storage = Storage.of(new ItemStack(Material.DIAMOND, 3));
        Menu menu = Menu.chest(1, "Shared", view -> view.storage(0, 0, 1, 1, storage));
        RealPlayer bob = server.join("Bob");
        menus.open(bob.bukkit(), menu);
        open(menu);

        client.click(0, LEFT, ClickMode.CLICK.ordinal());
        bob.client().click(0, LEFT, ClickMode.CLICK.ordinal());
        server.ticks(2);

        assertEquals(3, client.cursor().getAmount());
        assertNull(bob.client().cursor());
        assertNull(bob.client().slot(0));
        assertNull(storage.get(0));
    }

    @Test
    public void twoPluginsWithTheirOwnToolkitTakeTurns() {
        Menus others = GuiToolkit.install(server.plugin());
        open(Menu.chest(1, "Mine", view -> {
            view.button(0, 0, Item.of(Material.STONE), player -> events.add("mine"));
            view.onClose(player -> events.add("mine closed"));
        }));

        others.open(alex.bukkit(), Menu.chest(1, "Theirs", view ->
                view.button(0, 0, Item.of(Material.DIRT), player -> events.add("theirs"))));
        server.ticks(2);
        click(0, LEFT, ClickMode.CLICK);

        assertEquals("\"Theirs\"", client.title());
        assertEquals(Arrays.asList("mine closed", "theirs"), events);
        assertFalse(menus.viewOf(alex.bukkit()).isPresent());
    }

    @Test
    public void quittingEndsTheMenu() {
        open(Menu.chest(1, "Menu", view -> {
            view.every(1, () -> events.add("tick"));
            view.onClose(player -> events.add("closed"));
        }));
        events.clear();

        Bukkit.getPluginManager().callEvent(new PlayerQuitEvent(alex.bukkit(), ""));
        server.ticks(5);

        assertEquals(Collections.singletonList("closed"), events);
    }

    @Test
    public void shuttingDownClosesEveryWindow() {
        open(Menu.chest(1, "Menu", view -> view.closeable(false)));

        menus.shutdown();
        server.ticks(2);

        assertNull(client.windowType());
    }

    @Test
    public void aToolkitCanBeInstalledAgainAfterShuttingDown() {
        menus.shutdown();
        menus = GuiToolkit.install(server.plugin());

        open(Menu.chest(1, "Again", view -> view.button(0, 0, Item.of(Material.STONE), player -> events.add("clicked"))));
        click(0, LEFT, ClickMode.CLICK);

        assertEquals("\"Again\"", client.title());
        assertEquals(Collections.singletonList("clicked"), events);
    }
}
