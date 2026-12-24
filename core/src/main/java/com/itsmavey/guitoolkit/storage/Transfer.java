package com.itsmavey.guitoolkit.storage;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Moves stacks between slots the way the vanilla client expects. Every method returns what is left over: the stack that
 * stays on the cursor or could not be stored. A slot that refuses a change keeps its stack, so nothing is lost or copied.
 */
public final class Transfer {

    private Transfer() {
    }

    public static ItemStack leftClick(StackSlot slot, ItemStack cursor) {
        ItemStack held = Stacks.orNull(cursor);
        ItemStack stored = slot.get();
        if (held == null) {
            return stored == null ? null : take(slot, stored.getAmount());
        }
        if (stored == null || stored.isSimilar(held)) {
            return place(slot, held, held.getAmount());
        }
        return exchange(slot, held);
    }

    public static ItemStack rightClick(StackSlot slot, ItemStack cursor) {
        ItemStack held = Stacks.orNull(cursor);
        ItemStack stored = slot.get();
        if (held == null) {
            return stored == null ? null : take(slot, (stored.getAmount() + 1) / 2);
        }
        if (stored == null || stored.isSimilar(held)) {
            return place(slot, held, 1);
        }
        return exchange(slot, held);
    }

    public static ItemStack take(StackSlot slot, int amount) {
        ItemStack stored = slot.get();
        if (stored == null || amount < 1 || !slot.releases(stored)) {
            return null;
        }
        int taken = Math.min(amount, stored.getAmount());
        return slot.set(Stacks.ofAmount(stored, stored.getAmount() - taken)) ? Stacks.ofAmount(stored, taken) : null;
    }

    public static ItemStack place(StackSlot slot, ItemStack stack, int amount) {
        ItemStack held = Stacks.orNull(stack);
        if (held == null) {
            return null;
        }
        int moved = Math.min(Math.min(amount, held.getAmount()), room(slot, held));
        ItemStack stored = slot.get();
        int present = stored == null ? 0 : stored.getAmount();
        if (moved < 1 || !slot.set(Stacks.ofAmount(held, present + moved))) {
            return held;
        }
        return Stacks.ofAmount(held, held.getAmount() - moved);
    }

    private static int room(StackSlot slot, ItemStack stack) {
        ItemStack stored = slot.get();
        if (!slot.accepts(stack) || stored != null && !stored.isSimilar(stack)) {
            return 0;
        }
        return Math.max(0, slot.limit(stack) - (stored == null ? 0 : stored.getAmount()));
    }

    public static ItemStack insert(List<? extends StackSlot> targets, ItemStack stack) {
        ItemStack left = Stacks.orNull(stack);
        for (StackSlot slot : targets) {
            if (left != null && slot.get() != null) {
                left = place(slot, left, left.getAmount());
            }
        }
        for (StackSlot slot : targets) {
            if (left != null && slot.get() == null) {
                left = place(slot, left, left.getAmount());
            }
        }
        return left;
    }

    /**
     * Moves as much of one slot's stack as fits into the targets. The result is null unless a target refused its share
     * and the slot refused to take it back.
     */
    public static ItemStack move(StackSlot source, List<? extends StackSlot> targets) {
        ItemStack stored = Stacks.copy(source.get());
        if (stored == null) {
            return null;
        }
        int room = targets.stream().mapToInt(slot -> room(slot, stored)).sum();
        ItemStack left = insert(targets, take(source, room));
        if (left == null) {
            return null;
        }
        ItemStack remaining = source.get();
        int kept = remaining == null ? 0 : remaining.getAmount();
        return source.set(Stacks.ofAmount(stored, kept + left.getAmount())) ? null : left;
    }

    /**
     * Gathers matching stacks onto the cursor, partial stacks first.
     */
    public static ItemStack collect(List<? extends StackSlot> sources, ItemStack cursor) {
        ItemStack held = Stacks.orNull(cursor);
        if (held == null) {
            return null;
        }
        int wanted = held.getMaxStackSize();
        int amount = held.getAmount();
        for (boolean fullStacks : new boolean[]{false, true}) {
            for (StackSlot slot : sources) {
                ItemStack stored = slot.get();
                if (amount < wanted && stored != null && stored.isSimilar(held)
                        && fullStacks == stored.getAmount() >= stored.getMaxStackSize()) {
                    ItemStack taken = take(slot, wanted - amount);
                    amount += taken == null ? 0 : taken.getAmount();
                }
            }
        }
        return Stacks.ofAmount(held, amount);
    }

    /**
     * Drags the cursor over several slots, giving each an equal share, or one item each when {@code single}.
     */
    public static ItemStack spread(List<? extends StackSlot> targets, ItemStack cursor, boolean single) {
        ItemStack held = Stacks.orNull(cursor);
        List<StackSlot> open = new ArrayList<>();
        for (StackSlot slot : targets) {
            if (held != null && slot.accepts(held) && (slot.get() == null || slot.get().isSimilar(held))) {
                open.add(slot);
            }
        }
        if (open.isEmpty()) {
            return held;
        }
        int share = single ? 1 : Math.max(1, held.getAmount() / open.size());
        ItemStack left = held;
        for (StackSlot slot : open) {
            left = place(slot, left, share);
        }
        return left;
    }

    /**
     * Swaps two slots when both allow it, and otherwise changes nothing. The result is null unless a slot refused to take
     * back its own stack.
     */
    public static ItemStack swap(StackSlot first, StackSlot second) {
        ItemStack fromFirst = Stacks.copy(first.get());
        ItemStack fromSecond = Stacks.copy(second.get());
        if (!canReplace(first, fromFirst, fromSecond) || !canReplace(second, fromSecond, fromFirst) || !second.set(null)) {
            return null;
        }
        if (!first.set(fromSecond)) {
            return second.set(fromSecond) ? null : fromSecond;
        }
        if (second.set(fromFirst)) {
            return null;
        }
        if (!first.set(fromFirst)) {
            return fromFirst;
        }
        return second.set(fromSecond) ? null : fromSecond;
    }

    private static ItemStack exchange(StackSlot slot, ItemStack held) {
        ItemStack stored = Stacks.copy(slot.get());
        return canReplace(slot, stored, held) && slot.set(held.clone()) ? stored : held;
    }

    private static boolean canReplace(StackSlot slot, ItemStack leaving, ItemStack arriving) {
        return (leaving == null || slot.releases(leaving))
                && (arriving == null || slot.accepts(arriving) && arriving.getAmount() <= slot.limit(arriving));
    }
}
