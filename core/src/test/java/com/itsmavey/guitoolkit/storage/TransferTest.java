package com.itsmavey.guitoolkit.storage;

import com.itsmavey.guitoolkit.testing.TestServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class TransferTest {

    @BeforeClass
    public static void installServer() {
        TestServer.install();
    }

    @Test
    public void leftClickTakesTheWholeStackWithAnEmptyCursor() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5));

        ItemStack held = Transfer.leftClick(slot, null);

        assertEquals(5, held.getAmount());
        assertNull(slot.get());
    }

    @Test
    public void leftClickOnAnEmptySlotWithAnEmptyCursorDoesNothing() {
        FakeSlot slot = FakeSlot.empty();

        assertNull(Transfer.leftClick(slot, null));
        assertNull(slot.get());
    }

    @Test
    public void leftClickMergesMatchingStacks() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5));

        ItemStack left = Transfer.leftClick(slot, stack(Material.DIRT, 3));

        assertNull(left);
        assertEquals(8, slot.get().getAmount());
    }

    @Test
    public void leftClickLeavesTheRemainderWhenTheSlotIsFull() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 60)).limit(64);

        ItemStack left = Transfer.leftClick(slot, stack(Material.DIRT, 10));

        assertEquals(6, left.getAmount());
        assertEquals(64, slot.get().getAmount());
    }

    @Test
    public void leftClickExchangesDifferentStacks() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5));

        ItemStack held = Transfer.leftClick(slot, stack(Material.STONE, 2));

        assertEquals(Material.DIRT, held.getType());
        assertEquals(5, held.getAmount());
        assertEquals(Material.STONE, slot.get().getType());
        assertEquals(2, slot.get().getAmount());
    }

    @Test
    public void leftClickExchangeFailsWhenTheSlotRefusesToReleaseItsStack() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5)).keeping();

        ItemStack held = Transfer.leftClick(slot, stack(Material.STONE, 2));

        assertEquals(Material.STONE, held.getType());
        assertEquals(Material.DIRT, slot.get().getType());
    }

    @Test
    public void rightClickTakesHalfRoundedUp() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5));

        ItemStack held = Transfer.rightClick(slot, null);

        assertEquals(3, held.getAmount());
        assertEquals(2, slot.get().getAmount());
    }

    @Test
    public void rightClickPlacesOneAtATime() {
        FakeSlot slot = FakeSlot.empty();

        ItemStack held = Transfer.rightClick(slot, stack(Material.DIRT, 5));

        assertEquals(4, held.getAmount());
        assertEquals(1, slot.get().getAmount());
    }

    @Test
    public void takeRefusesAnAmountBelowOne() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5));

        assertNull(Transfer.take(slot, 0));
        assertEquals(5, slot.get().getAmount());
    }

    @Test
    public void takeRefusesWhenTheSlotKeepsItsStack() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5)).keeping();

        assertNull(Transfer.take(slot, 5));
        assertEquals(5, slot.get().getAmount());
    }

    @Test
    public void takeLeavesTheSlotUntouchedWhenTheCommitFails() {
        FakeSlot slot = FakeSlot.holding(stack(Material.DIRT, 5)).thenReturn(false);

        assertNull(Transfer.take(slot, 5));
        assertEquals(5, slot.get().getAmount());
    }

    @Test
    public void placeRefusesANullStack() {
        FakeSlot slot = FakeSlot.empty();

        assertNull(Transfer.place(slot, null, 1));
    }

    @Test
    public void placeRefusesAStackTheSlotDoesNotAccept() {
        FakeSlot slot = FakeSlot.empty().refusingToAccept();

        ItemStack held = Transfer.place(slot, stack(Material.DIRT, 5), 5);

        assertEquals(5, held.getAmount());
        assertNull(slot.get());
    }

    @Test
    public void placeRefusesADissimilarStack() {
        FakeSlot slot = FakeSlot.holding(stack(Material.STONE, 1));

        ItemStack held = Transfer.place(slot, stack(Material.DIRT, 5), 5);

        assertEquals(5, held.getAmount());
        assertEquals(Material.STONE, slot.get().getType());
    }

    @Test
    public void placeStopsAtTheSlotLimit() {
        FakeSlot slot = FakeSlot.empty().limit(3);

        ItemStack held = Transfer.place(slot, stack(Material.DIRT, 5), 5);

        assertEquals(2, held.getAmount());
        assertEquals(3, slot.get().getAmount());
    }

    @Test
    public void insertFillsMatchingStacksBeforeEmptySlots() {
        FakeSlot partial = FakeSlot.holding(stack(Material.DIRT, 60)).limit(64);
        FakeSlot empty = FakeSlot.empty();

        ItemStack left = Transfer.insert(Arrays.asList(partial, empty), stack(Material.DIRT, 10));

        assertNull(left);
        assertEquals(64, partial.get().getAmount());
        assertEquals(6, empty.get().getAmount());
    }

    @Test
    public void insertReturnsWhatDidNotFit() {
        FakeSlot only = FakeSlot.empty().limit(4);

        ItemStack left = Transfer.insert(Arrays.<StackSlot>asList(only), stack(Material.DIRT, 10));

        assertEquals(6, left.getAmount());
        assertEquals(4, only.get().getAmount());
    }

    @Test
    public void moveSendsTheWholeStackWhenThereIsRoom() {
        FakeSlot source = FakeSlot.holding(stack(Material.DIRT, 5));
        FakeSlot target = FakeSlot.empty();

        ItemStack dropped = Transfer.move(source, Arrays.<StackSlot>asList(target));

        assertNull(dropped);
        assertNull(source.get());
        assertEquals(5, target.get().getAmount());
    }

    @Test
    public void moveChangesNothingWhenEveryTargetRefuses() {
        FakeSlot source = FakeSlot.holding(stack(Material.DIRT, 5));
        FakeSlot target = FakeSlot.empty().refusingToAccept();

        ItemStack dropped = Transfer.move(source, Arrays.<StackSlot>asList(target));

        assertNull(dropped);
        assertEquals(5, source.get().getAmount());
        assertNull(target.get());
    }

    @Test
    public void moveChangesNothingWhenTheSourceKeepsItsStack() {
        FakeSlot source = FakeSlot.holding(stack(Material.DIRT, 5)).keeping();
        FakeSlot target = FakeSlot.empty();

        ItemStack dropped = Transfer.move(source, Arrays.<StackSlot>asList(target));

        assertNull(dropped);
        assertEquals(5, source.get().getAmount());
        assertNull(target.get());
    }

    @Test
    public void moveKeepsTheRemainderInTheSourceWhenOnlyPartFits() {
        FakeSlot source = FakeSlot.holding(stack(Material.DIRT, 10));
        FakeSlot target = FakeSlot.empty().limit(4);

        ItemStack dropped = Transfer.move(source, Arrays.<StackSlot>asList(target));

        assertNull(dropped);
        assertEquals(6, source.get().getAmount());
        assertEquals(4, target.get().getAmount());
    }

    @Test
    public void collectGathersPartialStacksBeforeFullOnes() {
        FakeSlot partial = FakeSlot.holding(stack(Material.DIRT, 10));
        FakeSlot full = FakeSlot.holding(stack(Material.DIRT, 64));
        ItemStack cursor = stack(Material.DIRT, 50);

        ItemStack held = Transfer.collect(Arrays.<StackSlot>asList(full, partial), cursor);

        assertEquals(64, held.getAmount());
        assertNull(partial.get());
        assertEquals(60, full.get().getAmount());
    }

    @Test
    public void collectIgnoresSourcesOfAnotherKind() {
        FakeSlot other = FakeSlot.holding(stack(Material.STONE, 10));
        ItemStack cursor = stack(Material.DIRT, 1);

        ItemStack held = Transfer.collect(Arrays.<StackSlot>asList(other), cursor);

        assertEquals(1, held.getAmount());
        assertEquals(10, other.get().getAmount());
    }

    @Test
    public void collectWithAnEmptyCursorDoesNothing() {
        FakeSlot source = FakeSlot.holding(stack(Material.DIRT, 10));

        assertNull(Transfer.collect(Arrays.<StackSlot>asList(source), null));
        assertEquals(10, source.get().getAmount());
    }

    @Test
    public void spreadGivesEachOpenSlotAnEvenShare() {
        FakeSlot first = FakeSlot.empty();
        FakeSlot second = FakeSlot.empty();
        List<StackSlot> targets = Arrays.<StackSlot>asList(first, second);

        ItemStack left = Transfer.spread(targets, stack(Material.DIRT, 10), false);

        assertNull(left);
        assertEquals(5, first.get().getAmount());
        assertEquals(5, second.get().getAmount());
    }

    @Test
    public void spreadWithMoreSlotsThanItemsLeavesTheRestEmpty() {
        FakeSlot first = FakeSlot.empty();
        FakeSlot second = FakeSlot.empty();
        FakeSlot third = FakeSlot.empty();

        Transfer.spread(Arrays.<StackSlot>asList(first, second, third), stack(Material.DIRT, 2), false);

        assertEquals(1, first.get().getAmount());
        assertEquals(1, second.get().getAmount());
        assertNull(third.get());
    }

    @Test
    public void spreadGivesOneItemEachWhenSingle() {
        FakeSlot first = FakeSlot.empty();
        FakeSlot second = FakeSlot.empty();

        ItemStack left = Transfer.spread(Arrays.<StackSlot>asList(first, second), stack(Material.DIRT, 10), true);

        assertEquals(8, left.getAmount());
        assertEquals(1, first.get().getAmount());
        assertEquals(1, second.get().getAmount());
    }

    @Test
    public void spreadSkipsLockedSlots() {
        FakeSlot locked = FakeSlot.empty().refusingToAccept();
        FakeSlot open = FakeSlot.empty();

        ItemStack left = Transfer.spread(Arrays.<StackSlot>asList(locked, open), stack(Material.DIRT, 10), false);

        assertNull(left);
        assertNull(locked.get());
        assertEquals(10, open.get().getAmount());
    }

    @Test
    public void spreadWithNoOpenSlotKeepsTheWholeCursor() {
        FakeSlot locked = FakeSlot.empty().refusingToAccept();
        ItemStack cursor = stack(Material.DIRT, 10);

        ItemStack left = Transfer.spread(Arrays.<StackSlot>asList(locked), cursor, false);

        assertSame(cursor, left);
    }

    @Test
    public void swapExchangesBothSlotsWhenBothAllowIt() {
        FakeSlot first = FakeSlot.holding(stack(Material.DIRT, 3));
        FakeSlot second = FakeSlot.holding(stack(Material.STONE, 2));

        Transfer.swap(first, second);

        assertEquals(Material.STONE, first.get().getType());
        assertEquals(Material.DIRT, second.get().getType());
    }

    @Test
    public void swapChangesNothingWhenTheFirstSlotRefusesToReleaseItsStack() {
        FakeSlot first = FakeSlot.holding(stack(Material.DIRT, 3)).keeping();
        FakeSlot second = FakeSlot.holding(stack(Material.STONE, 2));

        Transfer.swap(first, second);

        assertEquals(Material.DIRT, first.get().getType());
        assertEquals(Material.STONE, second.get().getType());
    }

    @Test
    public void swapChangesNothingWhenTheSecondSlotRefusesToReleaseItsStack() {
        FakeSlot first = FakeSlot.holding(stack(Material.DIRT, 3));
        FakeSlot second = FakeSlot.holding(stack(Material.STONE, 2)).keeping();

        Transfer.swap(first, second);

        assertEquals(Material.DIRT, first.get().getType());
        assertEquals(Material.STONE, second.get().getType());
    }

    @Test
    public void swapRestoresTheFirstSlotWhenTheSecondRefusesToTakeItBack() {
        FakeSlot first = FakeSlot.holding(stack(Material.DIRT, 3));
        FakeSlot second = FakeSlot.holding(stack(Material.STONE, 2)).thenReturn(false);

        Transfer.swap(first, second);

        assertEquals(Material.DIRT, first.get().getType());
        assertEquals(3, first.get().getAmount());
        assertEquals(Material.STONE, second.get().getType());
    }

    @Test
    public void swapHandsBackTheStackThatNeitherSlotTakesAnymore() {
        FakeSlot first = FakeSlot.holding(stack(Material.DIRT, 3)).thenReturn(true, false);
        FakeSlot second = FakeSlot.holding(stack(Material.STONE, 2)).thenReturn(true, false);

        ItemStack left = Transfer.swap(first, second);

        assertEquals(stack(Material.DIRT, 3), left);
        assertEquals(stack(Material.STONE, 2), first.get());
        assertNull(second.get());
    }

    private static ItemStack stack(Material material, int amount) {
        return new ItemStack(material, amount);
    }

    private static final class FakeSlot implements StackSlot {

        private ItemStack stack;
        private boolean accepts = true;
        private boolean releases = true;
        private int limit = 64;
        private final Deque<Boolean> outcomes = new ArrayDeque<>();

        private FakeSlot(ItemStack stack) {
            this.stack = stack;
        }

        static FakeSlot holding(ItemStack stack) {
            return new FakeSlot(stack);
        }

        static FakeSlot empty() {
            return new FakeSlot(null);
        }

        FakeSlot refusingToAccept() {
            accepts = false;
            return this;
        }

        FakeSlot keeping() {
            releases = false;
            return this;
        }

        FakeSlot limit(int limit) {
            this.limit = limit;
            return this;
        }

        FakeSlot thenReturn(boolean... outcomes) {
            for (boolean outcome : outcomes) {
                this.outcomes.add(outcome);
            }
            return this;
        }

        @Override
        public ItemStack get() {
            return stack;
        }

        @Override
        public boolean set(ItemStack stack) {
            if (!outcomes.isEmpty() && !outcomes.poll()) {
                return false;
            }
            this.stack = stack;
            return true;
        }

        @Override
        public boolean accepts(ItemStack stack) {
            return accepts;
        }

        @Override
        public boolean releases(ItemStack stack) {
            return releases;
        }

        @Override
        public int limit(ItemStack stack) {
            return limit;
        }
    }
}
