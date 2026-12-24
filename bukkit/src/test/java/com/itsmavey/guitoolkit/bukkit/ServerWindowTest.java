package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.WindowSpec;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.testing.Stub;
import com.itsmavey.guitoolkit.testing.TestInventory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ServerWindowTest {

    private static final int TOP_SIZE = 9;

    private final Viewer viewer = new Viewer();
    private final Player player = Stub.of(Player.class, viewer);
    private final List<String> sent = new ArrayList<>();
    private final Inventory cover = TestInventory.chest(36);
    private boolean refused;

    @Test
    public void whatWasSetWhileClosedIsShownOnOpening() {
        FakeWindow window = window(true);
        window.title("later");
        window.property(3, 7);
        window.slot(TOP_SIZE + 35, new ItemStack(Material.DIRT));

        window.open();

        assertEquals(Arrays.asList("show later", "cover", "property 3=7"), sent);
        assertEquals(Material.DIRT, cover.getItem(35).getType());
    }

    @Test
    public void propertiesAreSentAgainAfterANewTitle() {
        FakeWindow window = window(false);
        window.open();
        window.property(3, 7);
        sent.clear();

        window.title("new");

        assertEquals(Arrays.asList("title new", "property 3=7"), sent);
    }

    @Test
    public void nothingIsSentWhenAnotherPluginRefusesTheWindow() {
        refused = true;
        FakeWindow window = window(true);
        window.property(3, 7);

        window.open();

        assertEquals(Collections.singletonList("show first"), sent);
    }

    @Test
    public void aCoveredInventoryIsShownAgainInAWindowThatReplacesThisOne() {
        FakeWindow window = window(true);
        window.open();
        window.open = false;

        window.closed();

        assertEquals(1, viewer.updates);
    }

    @Test
    public void aClosedWindowNoLongerDrawsOverTheInventory() {
        FakeWindow window = window(true);
        window.open();
        window.open = false;
        window.closed();

        window.slot(TOP_SIZE, new ItemStack(Material.DIRT));

        assertNull(cover.getItem(0));
    }

    @Test
    public void onlyAnOpenWindowSendsItsSlots() {
        FakeWindow window = window(true);
        window.slot(0, new ItemStack(Material.DIRT));
        assertEquals(Collections.emptyList(), sent);
        window.open();
        sent.clear();

        window.slot(0, new ItemStack(Material.STONE));
        window.slot(TOP_SIZE, new ItemStack(Material.STONE));

        assertEquals(Arrays.asList("slot 0", "slot " + TOP_SIZE), sent);
    }

    @Test
    public void closingCorrectsWhatTheClientShows() {
        FakeWindow window = window(false);
        window.open();
        sent.clear();

        window.closed();

        assertEquals(Arrays.asList("close late", "real inventory"), sent);
    }

    @Test
    public void theResultIsSentAfterTheSlotsItWouldBeMadeOf() {
        FakeWindow window = new FakeWindow(new WindowSpec(WindowType.ANVIL, 1, "first", false));
        window.property(0, 5);
        window.open();
        assertEquals(Arrays.asList("show first", "slot 2 again", "property 0=5"), sent);
        sent.clear();

        window.slot(1, new ItemStack(Material.DIRT));
        assertEquals(Arrays.asList("slot 1", "slot 2 again", "property 0=5"), sent);
        sent.clear();

        window.resend();
        assertEquals(Arrays.asList("slot 2 again", "property 0=5"), sent);
        assertEquals(1, viewer.updates);
    }

    @Test
    public void aWindowOfTheSameShapeIsReplacedWithoutOpeningAnother() {
        FakeWindow left = window(true);
        left.open();
        FakeWindow next = window(true);
        next.property(3, 7);
        next.title("next");
        next.slot(TOP_SIZE, new ItemStack(Material.DIRT));
        sent.clear();

        assertTrue(next.replace(left));
        left.closed();

        assertEquals(Arrays.asList("replace next", "cover", "property 3=7"), sent);
        assertEquals(Material.DIRT, cover.getItem(0).getType());
        assertTrue(next.isOpen());
        assertFalse(left.isOpen());
        assertEquals(0, viewer.updates);
    }

    @Test
    public void aWindowOfAnotherShapeIsNotReplaced() {
        FakeWindow left = window(false);
        left.open();
        sent.clear();

        assertFalse(window(true).replace(left));

        assertEquals(Collections.emptyList(), sent);
        assertTrue(left.isOpen());
    }

    private FakeWindow window(boolean coversPlayerInventory) {
        return new FakeWindow(new WindowSpec(WindowType.CHEST, 1, "first", coversPlayerInventory));
    }

    public static final class Viewer {

        private int updates;

        public boolean isOnline() {
            return true;
        }

        public void updateInventory() {
            updates++;
        }
    }

    private final class RecordingWindows implements OpenWindows {

        @Override
        public void title(Player viewer, WindowSpec spec, String title) {
            sent.add("title " + title);
        }

        @Override
        public void replace(Player viewer, WindowSpec spec, String title) {
            sent.add("replace " + title);
        }

        @Override
        public boolean send(Player viewer, int slot) {
            return sent.add("slot " + slot);
        }

        @Override
        public void sendAgain(Player viewer, int slot) {
            sent.add("slot " + slot + " again");
        }

        @Override
        public void closeLate(Player viewer, long millisSinceShown) {
            sent.add("close late");
        }

        @Override
        public void property(Player viewer, int id, int value) {
            sent.add("property " + id + "=" + value);
        }

        @Override
        public void showRealInventory(Player viewer) {
            sent.add("real inventory");
        }

        @Override
        public Inventory coverPlayerInventory(Player viewer, ItemStack[] contents) {
            sent.add("cover");
            cover.setContents(contents);
            return cover;
        }
    }

    private final class FakeWindow extends ServerWindow {

        private boolean open;

        private FakeWindow(WindowSpec spec) {
            super(player, spec, new RecordingWindows());
        }

        @Override
        protected void show(String title) {
            sent.add("show " + title);
            open = !refused;
        }

        @Override
        protected boolean swap(ServerWindow other) {
            open = true;
            ((FakeWindow) other).open = false;
            return true;
        }

        @Override
        protected void draw(int slot, ItemStack stack) {
        }

        @Override
        public boolean isOpen() {
            return open;
        }
    }
}
