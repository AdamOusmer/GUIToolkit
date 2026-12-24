package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.storage.StackSlot;
import com.itsmavey.guitoolkit.storage.Stacks;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

final class PlayerSlot implements StackSlot {

    static final int COUNT = 36;

    private static final int HOTBAR = 9;

    private final Player player;
    private final int index;

    PlayerSlot(Player player, int windowOffset) {
        this.player = player;
        this.index = windowOffset < COUNT - HOTBAR ? windowOffset + HOTBAR : windowOffset - (COUNT - HOTBAR);
    }

    static PlayerSlot hotbar(Player player, int button) {
        return new PlayerSlot(player, COUNT - HOTBAR + button);
    }

    /**
     * Vanilla fills the player's inventory backwards on a shift click, starting with the last hotbar slot.
     */
    static List<StackSlot> inShiftClickOrder(Player player) {
        List<StackSlot> slots = new ArrayList<>(COUNT);
        for (int offset = COUNT - 1; offset >= 0; offset--) {
            slots.add(new PlayerSlot(player, offset));
        }
        return slots;
    }

    @Override
    public ItemStack get() {
        return Stacks.copy(player.getInventory().getItem(index));
    }

    @Override
    public boolean set(ItemStack stack) {
        player.getInventory().setItem(index, stack);
        return true;
    }
}
