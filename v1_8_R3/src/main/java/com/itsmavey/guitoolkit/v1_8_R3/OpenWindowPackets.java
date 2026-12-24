package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.WindowSpec;
import com.itsmavey.guitoolkit.platform.WindowType;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.PacketPlayOutOpenWindow;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Names windows the way the client knows them. The client opens some windows only when they claim to have no slots.
 */
final class OpenWindowPackets {

    private static final Map<WindowType, String> NAMES = new HashMap<>();
    private static final Collection<WindowType> SENT_WITHOUT_SLOTS =
            Arrays.asList(WindowType.WORKBENCH, WindowType.ENCHANTING_TABLE, WindowType.ANVIL);

    static {
        NAMES.put(WindowType.CHEST, "minecraft:chest");
        NAMES.put(WindowType.HOPPER, "minecraft:hopper");
        NAMES.put(WindowType.DISPENSER, "minecraft:dispenser");
        NAMES.put(WindowType.DROPPER, "minecraft:dropper");
        NAMES.put(WindowType.FURNACE, "minecraft:furnace");
        NAMES.put(WindowType.BREWING_STAND, "minecraft:brewing_stand");
        NAMES.put(WindowType.WORKBENCH, "minecraft:crafting_table");
        NAMES.put(WindowType.ENCHANTING_TABLE, "minecraft:enchanting_table");
        NAMES.put(WindowType.ANVIL, "minecraft:anvil");
        NAMES.put(WindowType.BEACON, "minecraft:beacon");
        NAMES.put(WindowType.MERCHANT, "minecraft:villager");
    }

    private OpenWindowPackets() {
    }

    static PacketPlayOutOpenWindow of(int windowId, WindowSpec spec, String title) {
        int slots = SENT_WITHOUT_SLOTS.contains(spec.type()) ? 0 : spec.size();
        return new PacketPlayOutOpenWindow(windowId, NAMES.get(spec.type()), new ChatComponentText(title), slots);
    }
}
