package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.bukkit.OpenWindows;
import com.itsmavey.guitoolkit.platform.WindowInput;
import com.itsmavey.guitoolkit.platform.WindowProperty;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import org.bukkit.entity.Player;

/**
 * The client asks a level for every new name, and takes the items away with the result, unless it is told a cost of 0.
 */
final class AnvilWindow extends SpecialWindow {

    AnvilWindow(Player viewer, WindowSpec spec, OpenWindows openWindows, WindowInput input) {
        super(viewer, spec, openWindows,
                (player, display, resendDetails) -> new AnvilContainer(player, display, input, resendDetails));
        property(WindowProperty.ANVIL_COST.id(), 0);
    }
}
