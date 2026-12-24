package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.MenuEvents;
import com.itsmavey.guitoolkit.testing.Stub;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class MenuListenerTest {

    private final RecordingEvents events = new RecordingEvents();
    private final Plugin ownPlugin = Stub.of(Plugin.class, new Object());
    private final Plugin otherPlugin = Stub.of(Plugin.class, new Object());
    private boolean shutDown;
    private final MenuListener listener = new MenuListener(events, ownPlugin, () -> shutDown = true);
    private TestPlayer player;

    @Before
    public void createAPlayer() {
        player = new TestMenus().player("someone");
    }

    @Test
    public void cancelsAClickAndDispatchesIt() {
        events.clickResult = true;
        InventoryClickEvent event = clickEvent();
        listener.onClick(event);
        assertTrue(event.isCancelled());
        assertTrue(events.clicked);
    }

    @Test
    public void unCancelsAClickTheMenuDoesNotWant() {
        events.clickResult = false;
        InventoryClickEvent event = clickEvent();
        listener.onClick(event);
        assertFalse(event.isCancelled());
    }

    @Test
    public void keepsAClickCancelledWhenAnotherPluginAlreadyCancelledIt() {
        InventoryClickEvent event = clickEvent();
        event.setCancelled(true);
        listener.onClick(event);
        assertTrue(event.isCancelled());
        assertFalse(events.clicked);
    }

    @Test
    public void keepsTheClickCancelledWhenDispatchingThrowsAnError() {
        events.clickFailure = new Error("boom");
        InventoryClickEvent event = clickEvent();
        try {
            listener.onClick(event);
            fail("the error was swallowed");
        } catch (Error expected) {
            assertTrue(expected == events.clickFailure);
        }
        assertTrue(event.isCancelled());
    }

    @Test
    public void cancelsADragAndDispatchesIt() {
        events.dragResult = true;
        InventoryDragEvent event = dragEvent();
        listener.onDrag(event);
        assertTrue(event.isCancelled());
        assertTrue(events.dragged);
    }

    @Test
    public void unCancelsADragTheMenuDoesNotWant() {
        events.dragResult = false;
        InventoryDragEvent event = dragEvent();
        listener.onDrag(event);
        assertFalse(event.isCancelled());
    }

    @Test
    public void forwardsAClose() {
        InventoryCloseEvent event = new InventoryCloseEvent(view());
        listener.onClose(event);
        assertTrue(events.closed);
    }

    @Test
    public void forwardsWhatInterruptsAPlayer() {
        Location here = player.handle().getLocation();
        listener.onOpen(new InventoryOpenEvent(view()));
        listener.onTeleport(new PlayerTeleportEvent(player.handle(), here, here));
        listener.onDeath(new PlayerDeathEvent(player.handle(), Collections.emptyList(), 0, "died"));
        assertEquals(Arrays.asList("interrupted", "interrupted", "died"), events.interruptions);
    }

    @Test
    public void forwardsAQuit() {
        listener.onQuit(new PlayerQuitEvent(player.handle(), "bye"));
        assertTrue(events.quit);
    }

    @Test
    public void shutsDownOnlyForItsOwnPlugin() {
        listener.onPluginDisable(new PluginDisableEvent(otherPlugin));
        assertFalse(shutDown);
        listener.onPluginDisable(new PluginDisableEvent(ownPlugin));
        assertTrue(shutDown);
    }

    private InventoryView view() {
        return player.handle().getOpenInventory();
    }

    private InventoryClickEvent clickEvent() {
        return new InventoryClickEvent(view(), InventoryType.SlotType.CONTAINER, 0, ClickType.LEFT, InventoryAction.PICKUP_ALL);
    }

    private InventoryDragEvent dragEvent() {
        return new InventoryDragEvent(view(), null, new ItemStack(Material.STONE), false, new HashMap<>());
    }

    private final class RecordingEvents implements MenuEvents {

        private boolean clickResult;
        private boolean dragResult;
        private boolean clicked;
        private boolean dragged;
        private boolean closed;
        private boolean quit;
        private final List<String> interruptions = new ArrayList<>();
        private Error clickFailure;

        @Override
        public boolean click(Player clickedBy, int slot, ClickType type, InventoryAction action, int hotbarButton) {
            clicked = true;
            if (clickFailure != null) {
                throw clickFailure;
            }
            return clickResult;
        }

        @Override
        public boolean drag(Player draggedBy, Set<Integer> slots, DragType type) {
            dragged = true;
            return dragResult;
        }

        @Override
        public void closed(Player closedBy) {
            closed = true;
        }

        @Override
        public void interrupted(Player interrupted) {
            interruptions.add("interrupted");
        }

        @Override
        public void died(Player died) {
            interruptions.add("died");
        }

        @Override
        public void quit(Player quitBy) {
            quit = true;
        }
    }
}
