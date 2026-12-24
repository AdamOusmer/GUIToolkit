package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.storage.Storage;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PlayerInventoryTest {

    private static final int FIRST_PLAYER_SLOT = 9;

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void clicksInThePlayersInventoryAreCancelledByDefault() {
        Menu menu = Menu.chest(1, "Shop", view -> { });
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 9, ClickType.LEFT);

        assertTrue(cancelled);
    }

    @Test
    public void theListenerSeesAClickEvenWhileLocked() {
        List<ClickType> seen = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.onPlayerInventoryClick((p, click) -> seen.add(click.type())));
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 9, ClickType.LEFT);

        assertTrue(cancelled);
        assertEquals(1, seen.size());
    }

    @Test
    public void aClickNamesThePlayersOwnItem() {
        List<ItemStack> seen = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.onClick((p, click) -> seen.add(click.playerItem())));
        ItemStack apple = new ItemStack(Material.APPLE, 3);
        player.inventory().setItem(0, apple);
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.LEFT);
        toolkit.click(player, 9 + 27, ClickType.LEFT);

        assertEquals(Arrays.asList(null, apple), seen);
    }

    @Test
    public void aClickOnACoveredSlotIsNotInThePlayersInventory() {
        List<Boolean> sides = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();
        player.inventory().setItem(FIRST_PLAYER_SLOT, stack(Material.APPLE, 3));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.onClick((p, click) -> {
            sides.add(click.isInPlayerInventory());
            items.add(click.playerItem());
        })).coverPlayerInventory());

        toolkit.click(player, FIRST_PLAYER_SLOT);

        assertEquals(Arrays.asList(false), sides);
        assertNull(items.get(0));
    }

    @Test
    public void anUnlockedPlainClickIsLeftToTheServer() {
        Menu menu = Menu.chest(1, "Shop", MenuView::unlockPlayerInventory);
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 9, ClickType.LEFT);

        assertFalse(cancelled);
    }

    @Test
    public void shiftClickMovesTheItemIntoStorageWhenUnlocked() {
        Storage storage = Storage.of(3);
        Menu menu = Menu.chest(2, "Shop", view -> view.storage(0, 0, 3, 1, storage));
        toolkit.open(player, menu);
        player.inventory().setItem(FIRST_PLAYER_SLOT, stack(Material.DIRT, 5));

        boolean cancelled = toolkit.click(player, 18, ClickType.SHIFT_LEFT);

        assertTrue(cancelled);
        assertNull(player.inventory().getItem(FIRST_PLAYER_SLOT));
        assertEquals(5, storage.get(0).getAmount());
    }

    @Test
    public void doubleClickCollectsMatchingItemsFromTheInventoryWhenUnlocked() {
        Storage storage = Storage.of(1);
        storage.set(0, stack(Material.DIRT, 10));
        Menu menu = Menu.chest(2, "Shop", view -> view.storage(0, 0, 1, 1, storage));
        toolkit.open(player, menu);
        player.inventory().setItem(FIRST_PLAYER_SLOT, stack(Material.DIRT, 20));
        player.cursor(stack(Material.DIRT, 1));

        boolean cancelled = toolkit.click(player, 18, ClickType.DOUBLE_CLICK);

        assertTrue(cancelled);
        assertEquals(31, player.cursor().getAmount());
        assertNull(player.inventory().getItem(FIRST_PLAYER_SLOT));
    }

    @Test
    public void aDeniedInventoryActionStaysCancelledAndMovesNothing() {
        Storage storage = Storage.of(3);
        Menu menu = Menu.chest(2, "Shop", view -> {
            view.storage(0, 0, 3, 1, storage);
            view.deny(InventoryAction.MOVE_TO_OTHER_INVENTORY);
        });
        toolkit.open(player, menu);
        player.inventory().setItem(FIRST_PLAYER_SLOT, stack(Material.DIRT, 5));

        boolean cancelled = toolkit.click(player, 18, ClickType.SHIFT_LEFT);

        assertTrue(cancelled);
        assertEquals(5, player.inventory().getItem(FIRST_PLAYER_SLOT).getAmount());
        assertNull(storage.get(0));
    }

    @Test
    public void coveringTheInventoryLetsAWidgetHandleItsOwnSlot() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop",
                view -> view.playerInventory().button(0, 0, Item.of(Material.STONE), p -> clicks[0]++)).coverPlayerInventory();
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, FIRST_PLAYER_SLOT, ClickType.LEFT);

        assertTrue(cancelled);
        assertEquals(1, clicks[0]);
    }

    @Test
    public void coveringTheInventoryStillCancelsASlotWithNoWidget() {
        Menu menu = Menu.chest(1, "Shop", view -> { }).coverPlayerInventory();
        toolkit.open(player, menu);
        player.inventory().setItem(FIRST_PLAYER_SLOT + 5, stack(Material.DIRT, 3));

        boolean cancelled = toolkit.click(player, FIRST_PLAYER_SLOT + 5, ClickType.LEFT);

        assertTrue(cancelled);
        assertEquals(3, player.inventory().getItem(FIRST_PLAYER_SLOT + 5).getAmount());
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }

    @Test
    public void oneLayoutReachesFromTheMenuIntoTheCoveredInventory() {
        ItemStack apple = new ItemStack(Material.APPLE, 3);
        player.inventory().setItem(9, apple);
        toolkit.open(player, Menu.chest(1, "Shop", view -> {
            view.layout("x        ", "x        ", "         ", "         ", "        x");
            view.bind('x', Item.of(Material.DIAMOND));
        }).coverPlayerInventory());

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.DIAMOND, player.window().material(9));
        assertEquals(Material.DIAMOND, player.window().material(44));
        assertEquals(apple, player.inventory().getItem(9));
    }

    @Test
    public void anAllowedClickIsCorrectedWhileAnotherCorrectionIsOnItsWay() {
        Menu menu = Menu.chest(1, "Shop", MenuView::unlockPlayerInventory);
        toolkit.open(player, menu);
        assertFalse(toolkit.click(player, FIRST_PLAYER_SLOT, ClickType.LEFT));
        assertEquals(0, player.window().resends());

        assertTrue(toolkit.click(player, 0, ClickType.LEFT));
        assertFalse(toolkit.click(player, FIRST_PLAYER_SLOT, ClickType.LEFT));

        assertEquals(1, player.window().resends());
    }

    @Test
    public void anAllowedClickIsCorrectedAfterANewTitle() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Shop", MenuView::unlockPlayerInventory));
        view.title("New");

        toolkit.click(player, FIRST_PLAYER_SLOT, ClickType.LEFT);

        assertEquals(1, player.window().resends());
    }
}
