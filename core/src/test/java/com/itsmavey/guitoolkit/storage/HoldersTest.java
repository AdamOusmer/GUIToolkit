package com.itsmavey.guitoolkit.storage;

import com.itsmavey.guitoolkit.testing.Stub;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Hopper;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.junit.Test;

import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HoldersTest {

    private boolean loaded = true;
    private Class<? extends BlockState> present = Chest.class;
    private final World world = Stub.of(World.class, new Object() {
        public boolean isChunkLoaded(int x, int z) {
            return loaded && x == -1 && z == 1;
        }
    });
    private final Block block = Stub.of(Block.class, new Object() {
        public World getWorld() {
            return world;
        }

        public int getX() {
            return -3;
        }

        public int getZ() {
            return 17;
        }

        public BlockState getState() {
            return state(present);
        }
    });

    @Test
    public void aBlockIsPresentWhileTheSameKindStandsThere() {
        BooleanSupplier presence = Holders.presenceOf((Chest) state(Chest.class));
        assertTrue(presence.getAsBoolean());

        present = Hopper.class;
        assertFalse(presence.getAsBoolean());
    }

    @Test
    public void aBlockInAnUnloadedChunkIsGone() {
        loaded = false;

        assertFalse(Holders.presenceOf((Chest) state(Chest.class)).getAsBoolean());
    }

    @Test
    public void anInventoryWithoutAPlaceInTheWorldNeverDisappears() {
        assertTrue(Holders.presenceOf(null).getAsBoolean());
    }

    @Test
    public void aDoubleChestIsGoneWhenOneSideIsBroken() {
        BooleanSupplier presence = Holders.presenceOf(new DoubleChest(Stub.of(DoubleChestInventory.class, new Object() {
            public Inventory getLeftSide() {
                return side();
            }

            public Inventory getRightSide() {
                return side();
            }
        })));
        assertTrue(presence.getAsBoolean());

        present = Hopper.class;
        assertFalse(presence.getAsBoolean());

        present = BlockState.class;
        assertFalse(presence.getAsBoolean());
    }

    private Inventory side() {
        return Stub.of(Inventory.class, new Object() {
            public InventoryHolder getHolder() {
                BlockState current = state(present);
                return current instanceof InventoryHolder ? (InventoryHolder) current : null;
            }
        });
    }

    private BlockState state(Class<? extends BlockState> type) {
        return Stub.of(type, new Object() {
            public Block getBlock() {
                return block;
            }
        });
    }
}
