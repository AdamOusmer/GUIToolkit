package com.itsmavey.guitoolkit.storage;

import com.itsmavey.guitoolkit.testing.TestServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StorageTest {

    private final List<LogRecord> problems = new ArrayList<>();
    private final Handler handler = new Handler() {

        @Override
        public void publish(LogRecord record) {
            problems.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };

    @BeforeClass
    public static void installServer() {
        TestServer.install();
    }

    @Before
    public void captureStorageLogs() {
        Logger.getLogger(Storage.class.getName()).addHandler(handler);
    }

    @After
    public void releaseStorageLogs() {
        Logger.getLogger(Storage.class.getName()).removeHandler(handler);
    }

    @Test
    public void ofRejectsASizeBelowOne() {
        assertTrue(expectFailure(IllegalArgumentException.class, () -> Storage.of(0)).getMessage().contains("0"));
    }

    @Test
    public void newSlotsStartEmpty() {
        Storage storage = Storage.of(3);

        assertNull(storage.get(0));
        assertEquals(3, storage.size());
    }

    @Test
    public void getIndexOutOfBoundsNamesTheSlot() {
        Storage storage = Storage.of(2);

        assertTrue(expectFailure(IndexOutOfBoundsException.class, () -> storage.get(2)).getMessage().contains("Slot 2"));
    }

    @Test
    public void setStoresAndReportsTheChange() {
        Storage storage = Storage.of(1);
        List<String> changes = new ArrayList<>();
        storage.onChange(change -> changes.add(change.slot() + ": " + change.before() + " -> " + change.after()));

        boolean stored = storage.set(0, stack(Material.DIRT, 5));

        assertTrue(stored);
        assertEquals(5, storage.get(0).getAmount());
        assertEquals(Collections.singletonList("0: null -> ItemStack{DIRT x 5}"), changes);
    }

    @Test
    public void settingTheSameStackAgainDoesNotNotifyListeners() {
        Storage storage = Storage.of(1);
        storage.set(0, stack(Material.DIRT, 5));
        List<Object> changes = new ArrayList<>();
        storage.onChange(change -> changes.add(change.after()));

        boolean stored = storage.set(0, stack(Material.DIRT, 5));

        assertTrue(stored);
        assertTrue(changes.isEmpty());
    }

    @Test
    public void settingAirOnAnEmptySlotIsNoChange() {
        Storage storage = Storage.of(1);
        storage.adjust(change -> stack(Material.DIRT, change.after().getAmount()));

        boolean stored = storage.set(0, new ItemStack(Material.AIR));

        assertTrue(stored);
        assertTrue(problems.isEmpty());
    }

    @Test
    public void aGuardThatRefusesLeavesTheSlotUntouched() {
        Storage storage = Storage.of(1);
        storage.set(0, stack(Material.DIRT, 5));
        storage.guard(change -> false);
        List<Object> changes = new ArrayList<>();
        storage.onChange(change -> changes.add(change.after()));

        boolean stored = storage.set(0, stack(Material.DIRT, 1));

        assertFalse(stored);
        assertEquals(5, storage.get(0).getAmount());
        assertTrue(changes.isEmpty());
    }

    @Test
    public void aGuardThatThrowsRefusesTheChangeAndIsLogged() {
        Storage storage = Storage.of(1);
        storage.set(0, stack(Material.DIRT, 5));
        storage.guard(change -> {
            throw new IllegalStateException("boom");
        });

        boolean stored = storage.set(0, stack(Material.DIRT, 1));

        assertFalse(stored);
        assertEquals(5, storage.get(0).getAmount());
        assertEquals(1, problems.size());
    }

    @Test
    public void removingAGuardStopsItFromBeingAsked() {
        Storage storage = Storage.of(1);
        boolean[] asked = {false};
        storage.guard(change -> {
            asked[0] = true;
            return true;
        }).cancel();

        storage.set(0, stack(Material.DIRT, 1));

        assertFalse(asked[0]);
    }

    @Test
    public void everyListenerSeesChangesInTheOrderTheyHappened() {
        Storage storage = Storage.of(1);
        List<String> seen = new ArrayList<>();
        storage.onChange(change -> {
            if (change.after().getAmount() == 1) {
                storage.set(change.slot(), stack(Material.DIRT, 2));
            }
        });
        storage.onChange(change -> seen.add(
                (change.before() == null ? 0 : change.before().getAmount()) + " to " + change.after().getAmount()));

        storage.set(0, stack(Material.DIRT, 1));

        assertEquals(Arrays.asList("0 to 1", "1 to 2"), seen);
    }

    @Test
    public void aListenerThatThrowsIsLoggedButTheChangeStands() {
        Storage storage = Storage.of(1);
        storage.onChange(change -> {
            throw new IllegalStateException("boom");
        });

        boolean stored = storage.set(0, stack(Material.DIRT, 5));

        assertTrue(stored);
        assertEquals(5, storage.get(0).getAmount());
        assertEquals(1, problems.size());
    }

    @Test
    public void listenersHearLaterChangesAfterOneFailedWithAnError() {
        Storage storage = Storage.of(1);
        List<Integer> seen = new ArrayList<>();
        storage.onChange(change -> {
            seen.add(change.after().getAmount());
            if (seen.size() == 1) {
                throw new NoClassDefFoundError("replaced plugin");
            }
        });

        assertTrue(storage.set(0, stack(Material.DIRT, 1)));
        assertTrue(storage.set(0, stack(Material.DIRT, 2)));

        assertEquals(Arrays.asList(1, 2), seen);
        assertEquals(1, problems.size());
    }

    @Test
    public void removingAListenerStopsItFromBeingTold() {
        Storage storage = Storage.of(1);
        List<Object> changes = new ArrayList<>();
        storage.onChange(change -> changes.add(change.after())).cancel();

        storage.set(0, stack(Material.DIRT, 1));

        assertTrue(changes.isEmpty());
    }

    @Test
    public void changesMadeSilentlySkipGuardsAndListeners() {
        Storage storage = Storage.of(1);
        List<Object> changes = new ArrayList<>();
        storage.onChange(change -> changes.add(change.after()));
        storage.guard(change -> false);

        storage.silently(() -> storage.set(0, stack(Material.DIRT, 9)));

        assertEquals(9, storage.get(0).getAmount());
        assertTrue(changes.isEmpty());
    }

    @Test
    public void aFailingWriterLeavesTheSlotUnchanged() {
        ItemStack[] backing = new ItemStack[1];
        Storage storage = Storage.over(1, slot -> backing[slot], (slot, stack) -> {
            throw new IllegalStateException("no room outside");
        });

        boolean stored = storage.set(0, stack(Material.DIRT, 5));

        assertFalse(stored);
        assertNull(storage.get(0));
        assertEquals(1, problems.size());
    }

    @Test
    public void overReadsTheBackingInventoryOnCreation() {
        ItemStack[] backing = {stack(Material.DIRT, 2), null};
        Storage storage = Storage.over(2, slot -> backing[slot], (slot, stack) -> backing[slot] = stack);

        assertTrue(storage.isExternal());
        assertEquals(2, storage.get(0).getAmount());
        assertNull(storage.get(1));
    }

    @Test
    public void setOnAnExternalStorageWritesThrough() {
        ItemStack[] backing = new ItemStack[1];
        Storage storage = Storage.over(1, slot -> backing[slot], (slot, stack) -> backing[slot] = stack);

        storage.set(0, stack(Material.DIRT, 4));

        assertEquals(4, backing[0].getAmount());
    }

    @Test
    public void refreshNoticesAChangeMadeOutside() {
        ItemStack[] backing = new ItemStack[1];
        Storage storage = Storage.over(1, slot -> backing[slot], (slot, stack) -> backing[slot] = stack);
        backing[0] = stack(Material.DIRT, 7);

        storage.refresh();

        assertEquals(7, storage.get(0).getAmount());
    }

    @Test
    public void refreshOnAnOrdinaryStorageDoesNothing() {
        Storage storage = Storage.of(1);
        storage.set(0, stack(Material.DIRT, 3));

        storage.refresh();

        assertEquals(3, storage.get(0).getAmount());
    }

    @Test
    public void contentsReadsEverySlotInOrder() {
        Storage storage = Storage.of(3);
        storage.set(0, stack(Material.DIRT, 1));
        storage.set(2, stack(Material.STONE, 2));

        ItemStack[] contents = storage.contents();

        assertEquals(3, contents.length);
        assertEquals(Material.DIRT, contents[0].getType());
        assertNull(contents[1]);
        assertEquals(Material.STONE, contents[2].getType());
    }

    @Test
    public void contentsSetterRejectsMoreStacksThanSlots() {
        Storage storage = Storage.of(1);

        assertTrue(expectFailure(IllegalArgumentException.class,
                () -> storage.contents(stack(Material.DIRT, 1), stack(Material.STONE, 1))).getMessage().contains("2"));
    }

    @Test
    public void ofContentsFillsEverySlotFromTheVarargs() {
        Storage storage = Storage.of(stack(Material.DIRT, 1), stack(Material.STONE, 2));

        assertEquals(2, storage.size());
        assertEquals(Material.DIRT, storage.get(0).getType());
        assertEquals(Material.STONE, storage.get(1).getType());
    }

    @Test
    public void addStoresAsMuchAsFitsAndReturnsTheRest() {
        Storage storage = Storage.of(1);
        storage.limit(4);
        storage.set(0, stack(Material.DIRT, 2));

        ItemStack left = storage.add(stack(Material.DIRT, 5));

        assertEquals(4, storage.get(0).getAmount());
        assertEquals(3, left.getAmount());
    }

    @Test
    public void limitBelowOneIsRejected() {
        Storage storage = Storage.of(1);

        assertTrue(expectFailure(IllegalArgumentException.class, () -> storage.limit(0)).getMessage().contains("0"));
    }

    @Test
    public void limitCapsAtTheStacksOwnMaximum() {
        Storage storage = Storage.of(1);
        storage.limit(200);

        assertEquals(64, storage.slot(0).limit(stack(Material.DIRT, 1)));
    }

    @Test
    public void growingKeepsTheOldContentsAndLimits() {
        Storage storage = Storage.of(1);
        storage.limit(0, 4);
        storage.set(0, stack(Material.DIRT, 3));

        storage.resize(2);

        assertEquals(2, storage.size());
        assertEquals(3, storage.get(0).getAmount());
        assertEquals(4, storage.slot(0).limit(stack(Material.DIRT, 1)));
        assertNull(storage.get(1));
    }

    @Test
    public void shrinkingFailsWhileARemovedSlotStillHoldsAnItem() {
        Storage storage = Storage.of(2);
        storage.set(1, stack(Material.DIRT, 1));

        assertTrue(expectFailure(IllegalStateException.class, () -> storage.resize(1)).getMessage().contains("Slot 1"));
        assertEquals(2, storage.size());
    }

    @Test
    public void shrinkingSucceedsOnceTheRemovedSlotIsEmpty() {
        Storage storage = Storage.of(2);

        storage.resize(1);

        assertEquals(1, storage.size());
    }

    @Test
    public void resizeRejectsASizeBelowOne() {
        Storage storage = Storage.of(1);

        assertTrue(expectFailure(IllegalArgumentException.class, () -> storage.resize(0)).getMessage().contains("0"));
    }

    @Test
    public void resizingAnExternalStorageIsRejected() {
        ItemStack[] backing = new ItemStack[1];
        Storage storage = Storage.over(1, slot -> backing[slot], (slot, stack) -> backing[slot] = stack);

        expectFailure(IllegalStateException.class, () -> storage.resize(2));
    }

    @Test
    public void aSlotHonoursTheInsertionAndExtractionRules() {
        Storage storage = Storage.of(1);
        storage.accept((slot, stack) -> stack.getType() == Material.DIRT);
        storage.release((slot, stack) -> false);

        StackSlot slot = storage.slot(0);

        assertTrue(slot.accepts(stack(Material.DIRT, 1)));
        assertFalse(slot.accepts(stack(Material.STONE, 1)));
        assertFalse(slot.releases(stack(Material.DIRT, 1)));
    }

    @Test
    public void aSlotWritesThroughToTheStorage() {
        Storage storage = Storage.of(1);
        StackSlot slot = storage.slot(0);

        slot.set(stack(Material.DIRT, 2));

        assertEquals(2, storage.get(0).getAmount());
        assertEquals(2, slot.get().getAmount());
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }

    @Test
    public void anAdjustmentReplacesTheStackThatIsStoredAndReported() {
        Storage storage = Storage.of(1);
        List<Object> changes = new ArrayList<>();
        storage.adjust(change -> stack(Material.STONE, change.after().getAmount()));
        storage.onChange(change -> changes.add(change.after().getType()));

        storage.set(0, stack(Material.DIRT, 5));

        assertEquals(Material.STONE, storage.get(0).getType());
        assertEquals(5, storage.get(0).getAmount());
        assertEquals(Collections.singletonList(Material.STONE), changes);
    }

    @Test
    public void anAdjustmentThatThrowsRefusesTheChange() {
        Storage storage = Storage.of(1);
        storage.adjust(change -> {
            throw new IllegalStateException("boom");
        });

        assertFalse(storage.set(0, stack(Material.DIRT, 5)));

        assertNull(storage.get(0));
        assertEquals(1, problems.size());
    }

    @Test
    public void aChangeSaysWhetherItemsWereAddedRemovedOrSwappedAndHowMany() {
        Storage storage = Storage.of(1);
        List<String> seen = new ArrayList<>();
        storage.onChange(change -> seen.add(change.kind() + " +" + change.added() + " -" + change.removed()));

        storage.set(0, stack(Material.DIRT, 5));
        storage.set(0, stack(Material.DIRT, 2));
        storage.set(0, stack(Material.STONE, 4));
        storage.set(0, null);

        assertEquals(Arrays.asList("ADD +5 -0", "REMOVE +0 -3", "SWAP +4 -2", "REMOVE +0 -4"), seen);
    }
}
