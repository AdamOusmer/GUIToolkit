package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.storage.Storage;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.DragType;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class DragTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void aSingleSlotDragBecomesALeftClick() {
        Storage storage = Storage.of(1);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        player.cursor(stack(Material.DIRT, 5));

        boolean cancelled = toolkit.drag(player, DragType.EVEN, 0);

        assertTrue(cancelled);
        assertNull(player.cursor());
        assertEquals(5, storage.get(0).getAmount());
    }

    @Test
    public void aSingleSlotDragOfTypeSingleBecomesARightClick() {
        Storage storage = Storage.of(1);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        player.cursor(stack(Material.DIRT, 5));

        toolkit.drag(player, DragType.SINGLE, 0);

        assertEquals(4, player.cursor().getAmount());
        assertEquals(1, storage.get(0).getAmount());
    }

    @Test
    public void spreadingOverTheMenuGivesEveryCellAnEvenShare() {
        Storage storage = Storage.of(2);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 2, 1, storage)));
        player.cursor(stack(Material.DIRT, 10));

        toolkit.drag(player, DragType.EVEN, 0, 1);

        assertEquals(5, storage.get(0).getAmount());
        assertEquals(5, storage.get(1).getAmount());
        assertNull(player.cursor());
    }

    @Test
    public void aDragOverBothSidesMovesItemsOnBothAndReportsEachSideOnce() {
        Storage storage = Storage.of(1);
        List<Boolean> sides = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();
        toolkit.open(player, Menu.chest(2, "Shop", view -> {
            view.storage(0, 0, 1, 1, storage);
            view.onDrag((p, drag) -> {
                sides.add(drag.isInPlayerInventory());
                sizes.add(drag.slots().size());
            });
        }));
        player.cursor(stack(Material.DIRT, 10));

        toolkit.drag(player, DragType.EVEN, 0, 18);

        assertEquals(5, storage.get(0).getAmount());
        assertEquals(5, player.inventory().getItem(9).getAmount());
        assertNull(player.cursor());
        assertEquals(Arrays.asList(false, true), sides);
        assertEquals(Arrays.asList(1, 1), sizes);
    }

    @Test
    public void aDragOfTypeSingleGivesEveryCellOneItem() {
        Storage storage = Storage.of(2);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 2, 1, storage)));
        player.cursor(stack(Material.DIRT, 10));

        toolkit.drag(player, DragType.SINGLE, 0, 1);

        assertEquals(1, storage.get(0).getAmount());
        assertEquals(1, storage.get(1).getAmount());
        assertEquals(8, player.cursor().getAmount());
    }

    @Test
    public void aDragWithMoreCellsThanItemsLeavesTheRestEmpty() {
        Storage storage = Storage.of(3);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 3, 1, storage)));
        player.cursor(stack(Material.DIRT, 2));

        toolkit.drag(player, DragType.EVEN, 0, 1, 2);

        assertEquals(1, storage.get(0).getAmount());
        assertEquals(1, storage.get(1).getAmount());
        assertNull(storage.get(2));
        assertNull(player.cursor());
    }

    @Test
    public void aDragSkipsALockedCell() {
        Storage storage = Storage.of(2);
        storage.accept((slot, stack) -> slot != 1);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 2, 1, storage)));
        player.cursor(stack(Material.DIRT, 10));

        toolkit.drag(player, DragType.EVEN, 0, 1);

        assertEquals(10, storage.get(0).getAmount());
        assertNull(storage.get(1));
        assertNull(player.cursor());
    }

    @Test
    public void aDragOverACoveredPlayerInventoryLeavesTheRealOneAlone() {
        Menu menu = Menu.chest(1, "Shop", MenuView::unlockPlayerInventory).coverPlayerInventory();
        toolkit.open(player, menu);
        player.cursor(stack(Material.DIRT, 10));

        boolean cancelled = toolkit.drag(player, DragType.EVEN, 9, 10);

        assertTrue(cancelled);
        assertNull(player.inventory().getItem(9));
        assertNull(player.inventory().getItem(10));
        assertEquals(10, player.cursor().getAmount());
    }

    @Test
    public void aDragOverACoveredPlayerInventoryIsReportedOnceForTheMenu() {
        List<String> seen = new ArrayList<>();
        toolkit.open(player, Menu.chest(1, "Shop", view ->
                view.onDrag((p, drag) -> seen.add(drag.slots() + " " + drag.isInPlayerInventory()))).coverPlayerInventory());
        player.cursor(stack(Material.DIRT, 10));

        toolkit.drag(player, DragType.EVEN, 0, 9);

        assertEquals(Arrays.asList("[0, 9] false"), seen);
    }

    @Test
    public void aDragEntirelyWithinTheUnlockedInventoryIsLeftToTheServer() {
        Menu menu = Menu.chest(1, "Shop", MenuView::unlockPlayerInventory);
        toolkit.open(player, menu);
        player.cursor(stack(Material.DIRT, 6));

        boolean cancelled = toolkit.drag(player, DragType.EVEN, 9, 10);

        assertFalse(cancelled);
        assertNull(player.inventory().getItem(9));
        assertNull(player.inventory().getItem(10));
        assertEquals(6, player.cursor().getAmount());
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }
}
