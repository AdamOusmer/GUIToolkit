package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.StackSlot;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * Cells through which players put items into a {@link Storage} and take them out.
 */
public final class StorageRegion {

    private final Storage storage;
    private final Rules<InventoryAction> actions = new Rules<>(InventoryAction.class);
    private State<Integer> firstSlot = State.fixed(0);
    private Item placeholder;
    private boolean bulkMoves = true;

    StorageRegion(Pane pane, int[] cells, Storage storage) {
        this.storage = Objects.requireNonNull(storage, "storage");
        for (int index = 0; index < cells.length; index++) {
            pane.place(cells[index], new Cell(index));
        }
        pane.view().unlockPlayerInventory();
        if (storage.isExternal()) {
            pane.view().timer(1, () -> followSource(pane.view()));
        }
    }

    public Storage storage() {
        return storage;
    }

    /**
     * Shows the storage from this slot on. Pass a state to scroll or page through a storage larger than the region.
     */
    public StorageRegion from(State<Integer> firstSlot) {
        this.firstSlot = Objects.requireNonNull(firstSlot, "firstSlot");
        return this;
    }

    /**
     * Shows this item in empty slots. Players cannot take it, and their client does not drag items over it.
     */
    public StorageRegion placeholder(Item item) {
        this.placeholder = item;
        return this;
    }

    public StorageRegion deny(InventoryAction... actions) {
        this.actions.set(false, actions);
        return this;
    }

    public StorageRegion allow(InventoryAction... actions) {
        this.actions.set(true, actions);
        return this;
    }

    /**
     * When false, shift clicks and double clicks elsewhere skip this region, and only direct clicks reach it.
     */
    public StorageRegion bulkMoves(boolean allowed) {
        this.bulkMoves = allowed;
        return this;
    }

    private void followSource(MenuView view) {
        if (storage.exists()) {
            storage.refresh();
        } else {
            view.close();
        }
    }

    final class Cell extends Element implements StackSlot {

        private final int index;
        private boolean present;

        private Cell(int index) {
            this.index = index;
        }

        boolean allowsBulk(InventoryAction action) {
            return bulkMoves && actions.find(action).orElse(true);
        }

        @Override
        protected Item render() {
            return null;
        }

        @Override
        ItemStack paint() {
            present = false;
            present = exists();
            ItemStack stack = get();
            return stack == null && placeholder != null && present ? view().menus().painter().paint(placeholder) : stack;
        }

        @Override
        boolean ownsEmptySlot() {
            return present;
        }

        @Override
        protected boolean reactsTo(Click click) {
            ClickRouter clicks = view().clicks();
            boolean allowed = actions.find(click.action()).orElseGet(() -> clicks.allows(click.action()));
            return exists() && allowed && clicks.rule(click.type()).orElse(true);
        }

        @Override
        void clicked(Click click) {
            view().clicks().mover().click(this, click);
        }

        @Override
        public ItemStack get() {
            return exists() ? stored().get() : null;
        }

        @Override
        public boolean set(ItemStack stack) {
            return exists() && stored().set(stack);
        }

        @Override
        public boolean accepts(ItemStack stack) {
            return exists() && stored().accepts(stack);
        }

        @Override
        public boolean releases(ItemStack stack) {
            return exists() && stored().releases(stack);
        }

        @Override
        public int limit(ItemStack stack) {
            return stored().limit(stack);
        }

        private boolean exists() {
            return storageSlot() < storage.size();
        }

        private StackSlot stored() {
            return storage.slot(storageSlot());
        }

        private int storageSlot() {
            return firstSlot.get() + index;
        }
    }
}
