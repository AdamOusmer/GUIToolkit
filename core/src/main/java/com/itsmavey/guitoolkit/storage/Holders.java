package com.itsmavey.guitoolkit.storage;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.InventoryHolder;

import java.util.function.BooleanSupplier;

final class Holders {

    private static final int BLOCKS_PER_CHUNK_BITS = 4;

    private Holders() {
    }

    /**
     * Answers false once the block was broken or unloaded, or the entity died or left. Its inventory is lost to the game
     * then. A double chest finds its sides anew each time it is asked, so they are looked up here, while they exist.
     */
    static BooleanSupplier presenceOf(InventoryHolder holder) {
        if (holder instanceof DoubleChest) {
            BooleanSupplier left = presenceOf(((DoubleChest) holder).getLeftSide());
            BooleanSupplier right = presenceOf(((DoubleChest) holder).getRightSide());
            return () -> left.getAsBoolean() && right.getAsBoolean();
        }
        if (holder instanceof Entity) {
            return ((Entity) holder)::isValid;
        }
        return holder instanceof BlockState ? () -> stands((BlockState) holder) : () -> true;
    }

    private static boolean stands(BlockState state) {
        Block block = state.getBlock();
        return block.getWorld().isChunkLoaded(block.getX() >> BLOCKS_PER_CHUNK_BITS, block.getZ() >> BLOCKS_PER_CHUNK_BITS)
                && block.getState().getClass() == state.getClass();
    }
}
