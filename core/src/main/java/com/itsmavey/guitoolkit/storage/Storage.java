package com.itsmavey.guitoolkit.storage;

import com.itsmavey.guitoolkit.state.Signal;
import com.itsmavey.guitoolkit.state.Subscription;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Items that players may move around in a menu. It exists independently of any open menu, and every menu showing it is
 * redrawn when it changes. Use it on the main thread.
 */
public final class Storage {

    /**
     * Decides whether a stack may enter or leave a slot.
     */
    @FunctionalInterface
    public interface Rule {

        boolean allows(int slot, ItemStack stack);
    }

    /**
     * Writes one slot of an outside source. A null stack empties the slot.
     */
    @FunctionalInterface
    public interface Writer {

        void write(int slot, ItemStack stack);
    }

    private static final Logger LOGGER = Logger.getLogger(Storage.class.getName());

    private final IntFunction<ItemStack> reader;
    private final Writer writer;
    private final BooleanSupplier existence;
    private final Signal sizeSignal = new Signal();
    private final List<Function<Change, ItemStack>> adjustments = new CopyOnWriteArrayList<>();
    private final List<Predicate<Change>> guards = new CopyOnWriteArrayList<>();
    private final List<Consumer<Change>> listeners = new CopyOnWriteArrayList<>();
    private final Queue<Runnable> news = new ArrayDeque<>();
    private boolean tellingNews;
    private boolean silent;
    private ItemStack[] stacks;
    private Signal[] signals;
    private int[] limits;
    private Rule insertion = (slot, stack) -> true;
    private Rule extraction = (slot, stack) -> true;

    private Storage(int size, IntFunction<ItemStack> reader, Writer writer, BooleanSupplier existence) {
        if (size < 1) {
            throw new IllegalArgumentException("size must be at least 1, got " + size);
        }
        this.reader = reader;
        this.writer = writer;
        this.existence = existence;
        this.stacks = new ItemStack[size];
        this.signals = signals(size);
        this.limits = new int[size];
        Arrays.fill(limits, Integer.MAX_VALUE);
    }

    public static Storage of(int size) {
        return new Storage(size, null, null, () -> true);
    }

    public static Storage of(ItemStack... contents) {
        Storage storage = of(contents.length);
        storage.contents(contents);
        return storage;
    }

    /**
     * Shows an existing inventory, such as a chest block. Open menus follow changes made elsewhere, and close when the
     * block or entity it belongs to is gone.
     */
    public static Storage over(Inventory inventory) {
        return over(inventory.getSize(), inventory::getItem, inventory::setItem, Holders.presenceOf(inventory.getHolder()));
    }

    public static Storage over(int size, IntFunction<ItemStack> reader, Writer writer) {
        return over(size, reader, writer, () -> true);
    }

    private static Storage over(int size, IntFunction<ItemStack> reader, Writer writer, BooleanSupplier existence) {
        Storage storage = new Storage(size, Objects.requireNonNull(reader, "reader"), Objects.requireNonNull(writer, "writer"), existence);
        storage.refresh();
        return storage;
    }

    public int size() {
        sizeSignal.read();
        return stacks.length;
    }

    /**
     * True when the items live somewhere else and can change without this storage being told.
     */
    public boolean isExternal() {
        return reader != null;
    }

    /**
     * False once the block or entity behind an outside inventory is gone. Nothing can be changed anymore then.
     */
    public boolean exists() {
        return existence.getAsBoolean();
    }

    public ItemStack get(int slot) {
        signal(slot).read();
        return read(slot);
    }

    /**
     * Returns false, changing nothing, when a guard refused the change, something failed or this storage no longer
     * exists. A failing listener is only logged, so the caller always knows where the stack is.
     */
    public boolean set(int slot, ItemStack stack) {
        ItemStack before = read(slot);
        Change wanted = new Change(slot, before, Stacks.copy(stack));
        if (Stacks.same(before, wanted.after())) {
            return true;
        }
        if (!exists()) {
            return false;
        }
        if (silent) {
            return store(wanted);
        }
        Change[] change = {wanted};
        for (Function<Change, ItemStack> adjustment : adjustments) {
            if (!succeeds("adjustment", () -> change[0] = new Change(slot, before, Stacks.copy(adjustment.apply(change[0]))))) {
                return false;
            }
        }
        if (Stacks.same(before, change[0].after())) {
            return true;
        }
        for (Predicate<Change> guard : guards) {
            if (!agrees("guard", () -> guard.test(change[0]))) {
                return false;
            }
        }
        if (!store(change[0])) {
            return false;
        }
        listeners.forEach(listener -> news.add(() -> listener.accept(change[0])));
        tellNews();
        return true;
    }

    /**
     * Changes made by the action skip adjustments, guards and listeners. Open menus are still redrawn.
     */
    public void silently(Runnable action) {
        boolean outer = silent;
        silent = true;
        try {
            action.run();
        } finally {
            silent = outer;
        }
    }

    public ItemStack[] contents() {
        ItemStack[] copy = new ItemStack[size()];
        for (int slot = 0; slot < copy.length; slot++) {
            copy[slot] = get(slot);
        }
        return copy;
    }

    /**
     * Replaces everything, without adjustments, guards or listeners.
     */
    public void contents(ItemStack... contents) {
        if (contents.length > size()) {
            throw new IllegalArgumentException(contents.length + " stacks do not fit in " + size() + " slots");
        }
        silently(() -> {
            for (int slot = 0; slot < size(); slot++) {
                set(slot, slot < contents.length ? contents[slot] : null);
            }
        });
    }

    /**
     * Stores as much as fits and returns the rest, or null when everything fitted.
     */
    public ItemStack add(ItemStack stack) {
        return Transfer.insert(slots(), Stacks.copy(stack));
    }

    /**
     * Grows or shrinks the storage. New slots start without a limit. Shrinking fails while the removed slots still hold
     * items.
     */
    public void resize(int size) {
        if (isExternal()) {
            throw new IllegalStateException("The size of an outside inventory cannot be changed");
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be at least 1, got " + size);
        }
        for (int slot = size; slot < stacks.length; slot++) {
            if (stacks[slot] != null) {
                throw new IllegalStateException("Slot " + slot + " still holds " + stacks[slot]);
            }
        }
        int previous = stacks.length;
        Signal[] resized = signals(size);
        System.arraycopy(signals, 0, resized, 0, Math.min(previous, size));
        signals = resized;
        stacks = Arrays.copyOf(stacks, size);
        limits = Arrays.copyOf(limits, size);
        for (int slot = previous; slot < size; slot++) {
            limits[slot] = Integer.MAX_VALUE;
        }
        sizeSignal.changed();
    }

    public Storage accept(Rule rule) {
        this.insertion = Objects.requireNonNull(rule, "rule");
        return this;
    }

    public Storage release(Rule rule) {
        this.extraction = Objects.requireNonNull(rule, "rule");
        return this;
    }

    public Storage limit(int amount) {
        for (int slot = 0; slot < size(); slot++) {
            limit(slot, amount);
        }
        return this;
    }

    public Storage limit(int slot, int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("limit must be at least 1, got " + amount);
        }
        limits[check(slot)] = amount;
        return this;
    }

    /**
     * Stores what the function returns instead of the stack that was coming in. Nobody gets the difference: items it
     * adds are new, and items it leaves out are gone.
     */
    public Subscription adjust(Function<Change, ItemStack> adjustment) {
        adjustments.add(Objects.requireNonNull(adjustment, "adjustment"));
        return () -> adjustments.remove(adjustment);
    }

    /**
     * Sees a change before it happens and refuses it by returning false.
     */
    public Subscription guard(Predicate<Change> guard) {
        guards.add(Objects.requireNonNull(guard, "guard"));
        return () -> guards.remove(guard);
    }

    public Subscription onChange(Consumer<Change> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
        return () -> listeners.remove(listener);
    }

    /**
     * Redraws the slots of an outside inventory that changed since the last look.
     */
    public void refresh() {
        for (int slot = 0; isExternal() && slot < size(); slot++) {
            ItemStack current = Stacks.orNull(reader.apply(slot));
            if (!Stacks.same(stacks[slot], current)) {
                stacks[slot] = Stacks.copy(current);
                signals[slot].changed();
            }
        }
    }

    public StackSlot slot(int slot) {
        check(slot);
        return new StorageSlot(slot);
    }

    private List<StackSlot> slots() {
        StackSlot[] all = new StackSlot[size()];
        Arrays.setAll(all, this::slot);
        return Arrays.asList(all);
    }

    private boolean store(Change change) {
        return succeeds("source", () -> {
            if (writer != null) {
                writer.write(change.slot(), change.after());
            }
            stacks[change.slot()] = change.after();
            signals[change.slot()].changed();
        });
    }

    /**
     * A listener may change this storage again. That change is told after the current one, so all listeners see every
     * change in the order it happened.
     */
    private void tellNews() {
        if (tellingNews) {
            return;
        }
        tellingNews = true;
        try {
            for (Runnable next = news.poll(); next != null; next = news.poll()) {
                succeeds("listener", next);
            }
        } finally {
            tellingNews = false;
        }
    }

    private ItemStack read(int slot) {
        check(slot);
        return Stacks.copy(reader == null ? stacks[slot] : reader.apply(slot));
    }

    private Signal signal(int slot) {
        return signals[check(slot)];
    }

    private int check(int slot) {
        if (slot < 0 || slot >= stacks.length) {
            throw new IndexOutOfBoundsException("Slot " + slot + " is outside a storage of " + stacks.length + " slots");
        }
        return slot;
    }

    private static boolean agrees(String part, BooleanSupplier question) {
        boolean[] answer = new boolean[1];
        return succeeds(part, () -> answer[0] = question.getAsBoolean()) && answer[0];
    }

    private static boolean succeeds(String part, Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException | LinkageError e) {
            LOGGER.log(Level.SEVERE, "The " + part + " of a storage failed", e);
            return false;
        }
    }

    private static Signal[] signals(int size) {
        Signal[] signals = new Signal[size];
        Arrays.setAll(signals, slot -> new Signal());
        return signals;
    }

    private final class StorageSlot implements StackSlot {

        private final int slot;

        private StorageSlot(int slot) {
            this.slot = slot;
        }

        @Override
        public ItemStack get() {
            return Storage.this.get(slot);
        }

        @Override
        public boolean set(ItemStack stack) {
            return Storage.this.set(slot, stack);
        }

        @Override
        public boolean accepts(ItemStack stack) {
            return agrees("insertion rule", () -> insertion.allows(slot, stack));
        }

        @Override
        public boolean releases(ItemStack stack) {
            return agrees("extraction rule", () -> extraction.allows(slot, stack));
        }

        @Override
        public int limit(ItemStack stack) {
            return Math.min(limits[slot], stack.getMaxStackSize());
        }
    }
}
