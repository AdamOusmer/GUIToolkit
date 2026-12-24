package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.Storage;
import com.itsmavey.guitoolkit.testing.TestInventory;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StorageRegionTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void leftClickTakesTheWholeStackFromACell() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(5, player.cursor().getAmount());
        assertNull(storage.get(0));
    }

    @Test
    public void rightClickTakesHalfFromACell() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.RIGHT);

        assertEquals(3, player.cursor().getAmount());
        assertEquals(2, storage.get(0).getAmount());
    }

    @Test
    public void shiftClickMovesTheWholeStackToThePlayersInventory() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.SHIFT_LEFT);

        assertNull(storage.get(0));
        assertEquals(5, player.count(Material.DIRT));
        assertTrue(player.dropped().isEmpty());
    }

    @Test
    public void numberKeySwapsTheCellWithTheHotbarSlot() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.numberKey(player, 0, 2);

        assertNull(storage.get(0));
        assertEquals(5, player.inventory().getItem(2).getAmount());
    }

    @Test
    public void dropTakesOneItemFromTheCellAndThrowsItOnTheGround() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.DROP);

        assertEquals(4, storage.get(0).getAmount());
        assertEquals(1, player.dropped().size());
        assertEquals(1, player.dropped().get(0).getAmount());
    }

    @Test
    public void controlDropThrowsTheWholeStackOnTheGround() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.CONTROL_DROP);

        assertNull(storage.get(0));
        assertEquals(1, player.dropped().size());
        assertEquals(5, player.dropped().get(0).getAmount());
    }

    @Test
    public void doubleClickCollectsFromBothRegionsAndThePlayersInventory() {
        Storage storageA = Storage.of(stack(Material.DIRT, 10));
        Storage storageB = Storage.of(stack(Material.DIRT, 8));
        toolkit.open(player, Menu.chest(1, "Shop", view -> {
            view.storage(0, 0, 1, 1, storageA);
            view.storage(1, 0, 1, 1, storageB);
        }));
        player.inventory().setItem(9, stack(Material.DIRT, 5));
        player.cursor(stack(Material.DIRT, 1));

        toolkit.click(player, 0, ClickType.DOUBLE_CLICK);

        assertEquals(24, player.cursor().getAmount());
        assertNull(storageA.get(0));
        assertNull(storageB.get(0));
        assertNull(player.inventory().getItem(9));
    }

    @Test
    public void aPlaceholderCannotBeTakenEvenThoughItIsDrawn() {
        Storage storage = Storage.of(1);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage).placeholder(Item.of(Material.BARRIER))));

        assertEquals(Material.BARRIER, player.window().material(0));

        toolkit.click(player, 0, ClickType.LEFT);

        assertNull(player.cursor());
        assertNull(storage.get(0));
    }

    @Test
    public void theExtractionRuleKeepsAStackThatMayNotLeave() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        storage.release((slot, stack) -> false);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.LEFT);

        assertNull(player.cursor());
        assertEquals(5, storage.get(0).getAmount());
    }

    @Test
    public void theInsertionRuleRefusesAStackThatMayNotEnter() {
        Storage storage = Storage.of(1);
        storage.accept((slot, stack) -> false);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        player.cursor(stack(Material.DIRT, 3));

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(3, player.cursor().getAmount());
        assertNull(storage.get(0));
    }

    @Test
    public void aDeniedInventoryActionOnTheRegionIsIgnored() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop",
                view -> view.storage(0, 0, 1, 1, storage).deny(InventoryAction.PICKUP_ALL)));

        toolkit.click(player, 0, ClickType.LEFT);

        assertNull(player.cursor());
        assertEquals(5, storage.get(0).getAmount());
    }

    @Test
    public void regionLevelInventoryActionRulesOverrideTheMenuWideOnes() {
        Storage allowed = Storage.of(stack(Material.DIRT, 5));
        Storage denied = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> {
            view.deny(InventoryAction.PICKUP_ALL);
            view.storage(0, 0, 1, 1, allowed).allow(InventoryAction.PICKUP_ALL);
            view.allow(InventoryAction.PICKUP_HALF);
            view.storage(1, 0, 1, 1, denied).deny(InventoryAction.PICKUP_HALF);
        }));

        toolkit.click(player, 0, ClickType.LEFT);
        assertEquals(5, player.cursor().getAmount());

        player.cursor(null);
        toolkit.click(player, 1, ClickType.RIGHT);
        assertNull(player.cursor());
        assertEquals(5, denied.get(0).getAmount());
    }

    @Test
    public void aGuardThatRefusesEverythingLosesAndDuplicatesNothing() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        storage.guard(change -> false);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        toolkit.click(player, 0, ClickType.LEFT);
        assertNull(player.cursor());
        assertEquals(5, storage.get(0).getAmount());

        player.cursor(stack(Material.STONE, 2));
        toolkit.click(player, 0, ClickType.LEFT);
        assertEquals(Material.STONE, player.cursor().getType());
        assertEquals(5, storage.get(0).getAmount());

        toolkit.numberKey(player, 0, 0);
        assertEquals(5, storage.get(0).getAmount());
        assertNull(player.inventory().getItem(0));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void aSlotLimitCapsHowMuchItAccepts() {
        Storage storage = Storage.of(1);
        storage.limit(0, 3);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        player.cursor(stack(Material.DIRT, 10));

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(3, storage.get(0).getAmount());
        assertEquals(7, player.cursor().getAmount());
    }

    @Test
    public void bulkMovesFalseExcludesTheRegionFromShiftAndDoubleClickElsewhereButNotDirectClicks() {
        Storage bulk = Storage.of(1);
        Storage noBulk = Storage.of(stack(Material.DIRT, 4));
        toolkit.open(player, Menu.chest(2, "Shop", view -> {
            view.storage(0, 0, 1, 1, bulk);
            view.storage(1, 0, 1, 1, noBulk).bulkMoves(false);
        }));
        player.inventory().setItem(9, stack(Material.DIRT, 2));

        toolkit.click(player, 18, ClickType.SHIFT_LEFT);
        assertEquals(2, bulk.get(0).getAmount());
        assertEquals(4, noBulk.get(0).getAmount());
        assertNull(player.inventory().getItem(9));

        player.cursor(stack(Material.DIRT, 1));
        toolkit.click(player, 0, ClickType.DOUBLE_CLICK);
        assertEquals(3, player.cursor().getAmount());
        assertEquals(4, noBulk.get(0).getAmount());

        toolkit.click(player, 1, ClickType.SHIFT_LEFT);
        assertNull(noBulk.get(0));
        assertEquals(7, player.count(Material.DIRT));
    }

    @Test
    public void pagingBeyondTheEndShowsAndAcceptsNothing() {
        Storage storage = Storage.of(stack(Material.DIRT, 1), stack(Material.DIRT, 1), stack(Material.DIRT, 1));
        MutableState<Integer> firstSlot = State.of(0);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 3, 1, storage).from(firstSlot)));

        firstSlot.set(10);
        player.cursor(stack(Material.DIRT, 2));
        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(Material.AIR, player.window().material(0));
        assertEquals(2, player.cursor().getAmount());
    }

    @Test
    public void aFailingFirstSlotLeavesTheRestOfTheMenuWorking() {
        MutableState<Integer> page = State.of(0);
        State<Integer> firstSlot = page.map(Arrays.asList(0, 1)::get);
        toolkit.open(player, Menu.chest(2, "Shop", view -> {
            view.storage(0, 0, 3, 1, Storage.of(stack(Material.DIRT, 1), null, null, null)).from(firstSlot);
            view.button(0, 1, Item.of(Material.ARROW), clicker -> page.set(0));
        }));

        page.set(5);
        toolkit.scheduler().settle();
        assertEquals(Material.AIR, player.window().material(0));
        assertEquals(3, toolkit.problems().size());

        toolkit.click(player, 9);
        assertEquals(Material.DIRT, player.window().material(0));
    }

    @Test
    public void oneStorageShownToTwoPlayersAtOnceSharesEveryChange() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        Menu menu = Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage));
        TestPlayer other = toolkit.player("Sam");
        toolkit.open(player, menu);
        toolkit.open(other, menu);

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(Material.AIR, other.window().material(0));
        assertNull(storage.get(0));
    }

    @Test
    public void storageOverARealInventoryPicksUpAChangeMadeOutside() {
        ItemStack[] backing = new ItemStack[1];
        Storage storage = Storage.over(1, slot -> backing[slot], (slot, stack) -> backing[slot] = stack);
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));

        backing[0] = stack(Material.DIRT, 7);
        toolkit.scheduler().tick();

        assertEquals(Material.DIRT, player.window().material(0));
        assertEquals(7, player.window().item(0).getAmount());
    }

    @Test
    public void resizingWhileOpenMakesTheNewSlotUsableAfterARefresh() {
        Storage storage = Storage.of(1);
        MenuView view = toolkit.open(player, Menu.chest(1, "Shop", layout -> layout.storage(0, 0, 2, 1, storage)));

        storage.resize(2);
        storage.set(1, stack(Material.DIRT, 3));
        view.refresh();
        toolkit.scheduler().settle();

        assertEquals(Material.DIRT, player.window().material(1));
    }

    @Test
    public void stacksWithDifferentMetaDoNotMerge() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        ItemStack named = stack(Material.DIRT, 5);
        ItemMeta meta = named.getItemMeta();
        meta.setDisplayName("Special");
        named.setItemMeta(meta);
        player.cursor(named);

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(5, storage.get(0).getAmount());
        assertEquals(5, player.cursor().getAmount());
        assertEquals("Special", storage.get(0).getItemMeta().getDisplayName());
        assertFalse(player.cursor().getItemMeta().hasDisplayName());
    }

    @Test
    public void stackSizesOneAndSixteenRoundTripThroughTheCursor() {
        Storage one = Storage.of(stack(Material.DIRT, 1));
        Storage sixteen = Storage.of(stack(Material.DIRT, 16));
        toolkit.open(player, Menu.chest(1, "Shop", view -> {
            view.storage(0, 0, 1, 1, one);
            view.storage(1, 0, 1, 1, sixteen);
        }));

        toolkit.click(player, 0, ClickType.LEFT);
        assertEquals(1, player.cursor().getAmount());
        assertNull(one.get(0));
        toolkit.click(player, 0, ClickType.LEFT);
        assertNull(player.cursor());
        assertEquals(1, one.get(0).getAmount());

        toolkit.click(player, 1, ClickType.LEFT);
        assertEquals(16, player.cursor().getAmount());
        assertNull(sixteen.get(0));
        toolkit.click(player, 1, ClickType.LEFT);
        assertNull(player.cursor());
        assertEquals(16, sixteen.get(0).getAmount());
    }

    @Test
    public void shiftClickIntoAFullPlayerInventoryKeepsTheItemInStorage() {
        Storage storage = Storage.of(stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.storage(0, 0, 1, 1, storage)));
        for (int slot = 0; slot < 36; slot++) {
            player.inventory().setItem(slot, stack(Material.STONE, 64));
        }

        boolean cancelled = toolkit.click(player, 0, ClickType.SHIFT_LEFT);

        assertTrue(cancelled);
        assertEquals(5, storage.get(0).getAmount());
        assertTrue(player.dropped().isEmpty());
        assertEquals(64, player.inventory().getItem(0).getAmount());
    }

    @Test
    public void randomClicksAndDragsNeverChangeTheTotalItemCount() {
        Storage storageA = Storage.of(stack(Material.DIRT, 10), stack(Material.DIRT, 10), stack(Material.DIRT, 10));
        Storage storageB = Storage.of(stack(Material.DIRT, 8), stack(Material.DIRT, 8), stack(Material.DIRT, 8));
        toolkit.open(player, Menu.chest(2, "Shop", view -> {
            view.storage(0, 0, 3, 1, storageA);
            view.storage(3, 0, 3, 1, storageB);
        }));
        player.inventory().setItem(9, stack(Material.DIRT, 5));
        player.inventory().setItem(20, stack(Material.DIRT, 3));

        int total = totalItems(storageA, storageB);
        ClickType[] types = {ClickType.LEFT, ClickType.RIGHT, ClickType.SHIFT_LEFT, ClickType.SHIFT_RIGHT,
                ClickType.DOUBLE_CLICK, ClickType.DROP, ClickType.CONTROL_DROP, ClickType.MIDDLE};
        Random random = new Random(1206177);

        for (int round = 0; round < 2000; round++) {
            int slot = random.nextInt(18 + 36);
            if (random.nextInt(4) == 0) {
                int count = 1 + random.nextInt(3);
                Integer[] slots = new Integer[count];
                for (int index = 0; index < count; index++) {
                    slots[index] = random.nextInt(18 + 36);
                }
                toolkit.drag(player, random.nextBoolean() ? DragType.EVEN : DragType.SINGLE, slots);
            } else if (random.nextInt(5) == 0) {
                toolkit.numberKey(player, slot, random.nextInt(9));
            } else {
                toolkit.click(player, slot, types[random.nextInt(types.length)]);
            }
            assertEquals("round " + round, total, totalItems(storageA, storageB));
        }
    }

    private int totalItems(Storage storageA, Storage storageB) {
        int total = 0;
        for (ItemStack stack : storageA.contents()) {
            total += amount(stack);
        }
        for (ItemStack stack : storageB.contents()) {
            total += amount(stack);
        }
        for (ItemStack stack : player.inventory().getContents()) {
            total += amount(stack);
        }
        total += amount(player.cursor());
        for (ItemStack stack : player.dropped()) {
            total += amount(stack);
        }
        return total;
    }

    private static int amount(ItemStack stack) {
        return stack == null ? 0 : stack.getAmount();
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }

    @Test
    public void whatWasPutInIsStillThereTheNextTime() {
        Storage storage = Storage.of(9);
        Menu bag = Menu.chest(1, "Bag", view -> view.storage(0, 0, 9, 1, storage));
        toolkit.open(player, bag);
        player.cursor(stack(Material.DIRT, 5));
        toolkit.click(player, 4, ClickType.LEFT);
        toolkit.escape(player);

        toolkit.open(player, bag);

        assertEquals(Material.DIRT, player.window().material(4));
        assertEquals(5, storage.get(4).getAmount());
    }

    @Test
    public void onlyTheNamedSlotsOfAnAnvilHoldItems() {
        Storage storage = Storage.of(1);
        toolkit.open(player, Menu.of(WindowType.ANVIL, "Combine", view -> {
            view.storage(WindowSlot.ANVIL_LEFT, storage);
            view.place(WindowSlot.ANVIL_RESULT, Button.of(Item.of(Material.DIAMOND)));
        }));
        player.inventory().setItem(9, stack(Material.DIRT, 5));

        for (ClickType type : new ClickType[]{ClickType.LEFT, ClickType.SHIFT_LEFT, ClickType.DROP}) {
            assertTrue(toolkit.click(player, 1, type));
            assertTrue(toolkit.click(player, 2, type));
        }
        assertEquals(0, player.count(Material.DIAMOND));

        toolkit.click(player, 3, ClickType.SHIFT_LEFT);
        assertEquals(5, storage.get(0).getAmount());
        assertEquals(Material.AIR, player.window().material(1));

        toolkit.click(player, 0, ClickType.SHIFT_LEFT);
        assertNull(storage.get(0));
        assertEquals(5, player.count(Material.DIRT));
    }

    @Test
    public void aMenuOverABrokenChestClosesAndGivesNothingAway() {
        boolean[] broken = {false};
        Storage storage = Storage.over(TestInventory.chest(9, broken));
        storage.set(0, stack(Material.DIRT, 5));
        toolkit.open(player, Menu.chest(1, "Chest", view -> view.storage(0, 0, 9, 1, storage)));

        broken[0] = true;
        toolkit.clickWithoutSettling(player, 0, ClickType.LEFT, -1);
        assertNull(player.cursor());
        toolkit.scheduler().ticks(2);

        assertNull(toolkit.view(player));
    }
}
