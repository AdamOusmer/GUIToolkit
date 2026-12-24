package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.WindowInput;
import net.minecraft.server.v1_8_R3.ContainerBeacon;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.InventorySubcontainer;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.Slot;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftInventoryView;

final class BeaconContainer extends ContainerBeacon {

    private final CraftInventoryView view;

    BeaconContainer(EntityPlayer player, InventorySubcontainer display, WindowInput input) {
        super(player.inventory, new ChosenEffects(input));
        this.view = DisplayView.of(player, display, this);
        DisplaySlots.replace(this, 0, new PaymentSlot(display));
    }

    @Override
    public CraftInventoryView getBukkitView() {
        return view;
    }

    /**
     * The server takes one item out of this slot when the player confirms the effects.
     */
    private static final class PaymentSlot extends Slot {

        private PaymentSlot(InventorySubcontainer display) {
            super(display, 0, 0, 0);
        }

        @Override
        public ItemStack a(int amount) {
            return inventory.getItem(0);
        }
    }

    /**
     * Stands in for the beacon block the server writes the chosen effects to.
     */
    private static final class ChosenEffects extends InventorySubcontainer {

        private static final int PRIMARY = 1;
        private static final int SECONDARY = 2;

        private final WindowInput input;
        private int primary;
        private int secondary;

        private ChosenEffects(WindowInput input) {
            super("Beacon", false, 1);
            this.input = input;
        }

        @Override
        public void b(int property, int value) {
            if (property == PRIMARY) {
                primary = value;
            } else if (property == SECONDARY) {
                secondary = value;
            }
        }

        @Override
        public void update() {
            input.effectsChosen(primary, secondary);
        }
    }
}
