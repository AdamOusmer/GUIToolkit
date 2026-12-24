package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.storage.StackSlot;
import com.itsmavey.guitoolkit.storage.Stacks;
import com.itsmavey.guitoolkit.storage.Transfer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.DragType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Moves real items between storage cells, the cursor and the player's inventory. The server's own move is always
 * cancelled first, so each click changes items exactly once.
 */
final class ItemMover {

    private static final double THROW_SPEED = 0.3;

    private final MenuView view;

    ItemMover(MenuView view) {
        this.view = view;
    }

    void click(StorageRegion.Cell cell, Click click) {
        Player player = click.player();
        switch (click.type()) {
            case LEFT:
                hold(Transfer.leftClick(cell, held()));
                break;
            case RIGHT:
                hold(Transfer.rightClick(cell, held()));
                break;
            case SHIFT_LEFT:
            case SHIFT_RIGHT:
                drop(Transfer.move(cell, playerSlots()));
                break;
            case NUMBER_KEY:
                if (!view.coversPlayerInventory()) {
                    drop(Transfer.swap(cell, PlayerSlot.hotbar(player, click.hotbarButton())));
                }
                break;
            case DROP:
                drop(Transfer.take(cell, 1));
                break;
            case CONTROL_DROP:
                drop(Transfer.take(cell, Integer.MAX_VALUE));
                break;
            case DOUBLE_CLICK:
                collect();
                break;
            default:
                break;
        }
    }

    void storeFrom(int playerSlot) {
        drop(Transfer.move(new PlayerSlot(view.viewer(), playerSlot), bulkCells(InventoryAction.MOVE_TO_OTHER_INVENTORY)));
    }

    void collect() {
        List<StackSlot> sources = bulkCells(InventoryAction.COLLECT_TO_CURSOR);
        sources.addAll(playerSlots());
        hold(Transfer.collect(sources, held()));
    }

    void spread(Set<Integer> slots, DragType type) {
        List<StackSlot> targets = new ArrayList<>();
        for (int slot : slots) {
            if (view.isPlayerSlot(slot)) {
                targets.add(new PlayerSlot(view.viewer(), slot - view.windowSize()));
            } else if (view.visibleAt(slot) instanceof StorageRegion.Cell) {
                targets.add((StorageRegion.Cell) view.visibleAt(slot));
            }
        }
        hold(Transfer.spread(targets, held(), type == DragType.SINGLE));
    }

    private List<StackSlot> playerSlots() {
        return view.coversPlayerInventory() ? Collections.emptyList() : PlayerSlot.inShiftClickOrder(view.viewer());
    }

    private List<StackSlot> bulkCells(InventoryAction action) {
        List<StackSlot> cells = new ArrayList<>();
        for (int slot = 0; slot < view.slotCount(); slot++) {
            Element element = view.visibleAt(slot);
            if (element instanceof StorageRegion.Cell && ((StorageRegion.Cell) element).allowsBulk(action)) {
                cells.add((StorageRegion.Cell) element);
            }
        }
        return cells;
    }

    private ItemStack held() {
        return Stacks.copy(view.viewer().getItemOnCursor());
    }

    private void hold(ItemStack stack) {
        if (!Stacks.same(held(), stack)) {
            view.viewer().setItemOnCursor(stack);
        }
    }

    private void drop(ItemStack stack) {
        if (stack != null) {
            Player player = view.viewer();
            Vector direction = player.getEyeLocation().getDirection();
            player.getWorld().dropItem(player.getEyeLocation(), stack).setVelocity(direction.multiply(THROW_SPEED));
        }
    }
}
