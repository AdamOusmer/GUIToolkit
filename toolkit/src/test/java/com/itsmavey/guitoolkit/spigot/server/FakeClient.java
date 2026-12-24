package com.itsmavey.guitoolkit.spigot.server;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Consumer;

import static org.junit.Assert.assertNull;

/**
 * Remembers what the server's packets make a client show, and sends the packets a client sends.
 */
final class FakeClient {

    private static final int FIRST_HOTBAR_SLOT = 36;
    private static final int ANVIL_RESULT = 2;
    private static final int ANVIL_COST = 0;
    private static final int NONE = -1;
    private static final Class<?> CRAFT_ITEM = Reflect.craft("inventory.CraftItemStack");

    private final Object player;
    private final Object network;
    private final Object channel;
    private final List<String> received = new ArrayList<>();
    private final Map<Integer, ItemStack> slots = new HashMap<>();
    private final Map<Integer, Integer> properties = new HashMap<>();
    private ItemStack cursor;
    private int window;
    private String windowType;
    private String title;
    private int size;
    private int transaction;
    private int bytes;
    private List<String> book = Collections.emptyList();

    FakeClient(Object console, Object player) {
        this.player = player;
        this.network = Reflect.create(Reflect.nms("NetworkManager"), Reflect.nms("EnumProtocolDirection").getEnumConstants()[0]);
        Object[] handlers = (Object[]) Array.newInstance(Reflect.type("io.netty.channel.ChannelHandler"), 1);
        handlers[0] = Reflect.create(Reflect.type("io.netty.channel.ChannelDuplexHandler"));
        this.channel = Reflect.create(Reflect.type("io.netty.channel.embedded.EmbeddedChannel"), (Object) handlers);
        Reflect.call(Reflect.call(channel, "pipeline"), "addFirst", "packet_handler", network);
        Reflect.set(network, "channel", channel);
        Reflect.call(network, "a", Reflect.nms("EnumProtocol").getEnumConstants()[1]);
        Reflect.create(Reflect.nms("PlayerConnection"), console, network, player);
    }

    String windowType() {
        read();
        return windowType;
    }

    String title() {
        read();
        return title;
    }

    int size() {
        read();
        return size;
    }

    ItemStack slot(int slot) {
        read();
        return slots.get(slot);
    }

    ItemStack cursor() {
        read();
        return cursor;
    }

    Integer property(int id) {
        read();
        return properties.get(id);
    }

    /**
     * The pages of the book on screen. The client ignores the request unless a written book is in the first hotbar slot.
     */
    List<String> book() {
        read();
        return book;
    }

    /**
     * The simple names of the packets since the last call.
     */
    List<String> takeReceived() {
        read();
        List<String> taken = new ArrayList<>(received);
        received.clear();
        return taken;
    }

    /**
     * The size of the packets since the last call, without the headers and compression of the connection.
     */
    int takeBytes() {
        read();
        int taken = bytes;
        bytes = 0;
        return taken;
    }

    /**
     * Forgets what the server sent without reading it.
     */
    void discard() {
        Reflect.call(channel, "runPendingTasks");
        ((Queue<?>) Reflect.call(channel, "outboundMessages")).clear();
    }

    /**
     * A left click that reaches the server's packet handler directly, as often as it is run.
     */
    Runnable directClick(int slot) {
        read();
        Object packet = Reflect.create(Reflect.nms("PacketPlayInWindowClick"));
        Reflect.call(packet, "a", clickData(window, slot, 0, 0));
        Object connection = Reflect.get(player, "playerConnection");
        Method receive = Reflect.method(connection.getClass(), "a", packet.getClass());
        return () -> Reflect.invoke(receive, connection, packet);
    }

    /**
     * Sends a click the way the 1.8.9 client numbers its buttons and modes.
     */
    void click(int slot, int button, int mode) {
        read();
        Object data = clickData(window, slot, button, mode);
        if (slot == resultSlot()) {
            inputSlots().forEach(input -> slots.put(input, null));
        }
        send("PacketPlayInWindowClick", data);
    }

    /**
     * Sends a click on an item the client has not received yet, which the server refuses.
     */
    void clickUnaware(int slot) {
        read();
        slots.remove(slot);
        send("PacketPlayInWindowClick", clickData(window, slot, 0, 0));
    }

    void rename(String text) {
        read();
        slots.put(ANVIL_RESULT, null);
        properties.put(ANVIL_COST, 1);
        payload("MC|ItemName", data -> write(data, "a", text));
    }

    void rightClickAir(ItemStack held) {
        Object data = data();
        write(data, "a", Reflect.create(Reflect.nms("BlockPosition"), -1, -1, -1), "writeByte", 255);
        writeItem(data, held);
        write(data, "writeByte", 0, "writeByte", 0, "writeByte", 0);
        send("PacketPlayInBlockPlace", data);
    }

    /**
     * Sends a click that the player made before the client received the packets of the action.
     */
    void clickLate(int slot, Runnable action) {
        read();
        int before = window;
        action.run();
        read();
        send("PacketPlayInWindowClick", clickData(before, slot, 0, 0));
    }

    void closeWindow() {
        read();
        Object data = data();
        write(data, "writeByte", window);
        window = 0;
        windowType = null;
        send("PacketPlayInCloseWindow", data);
    }

    /**
     * Sends a plugin message, which is how the client reports typed names, chosen effects and selected trades.
     */
    void payload(String channelName, Consumer<Object> content) {
        Object data = data();
        write(data, "a", channelName);
        content.accept(data);
        send("PacketPlayInCustomPayload", data);
    }

    /**
     * Finishes editing the sign at the origin of the world.
     */
    void sign(int height, String... lines) {
        Object data = data();
        write(data, "a", Reflect.create(Reflect.nms("BlockPosition"), 0, height, 0));
        for (String line : lines) {
            write(data, "a", "\"" + line + "\"");
        }
        send("PacketPlayInUpdateSign", data);
    }

    static Object data() {
        Object buffer = Reflect.callStatic(Reflect.type("io.netty.buffer.Unpooled"), "buffer");
        return Reflect.create(Reflect.nms("PacketDataSerializer"), buffer);
    }

    static void write(Object data, Object... methodsAndValues) {
        for (int index = 0; index < methodsAndValues.length; index += 2) {
            Reflect.call(data, (String) methodsAndValues[index], methodsAndValues[index + 1]);
        }
    }

    void send(String packetName, Object data) {
        Object packet = Reflect.create(Reflect.nms(packetName));
        Reflect.call(packet, "a", data);
        Reflect.call(channel, "writeInbound", (Object) new Object[]{packet});
        Reflect.call(channel, "checkException");
        assertNull("Kicked: " + Reflect.get(network, "n"), Reflect.get(network, "n"));
    }

    private Object clickData(int windowId, int slot, int button, int mode) {
        Object data = data();
        write(data, "writeByte", windowId, "writeShort", slot, "writeByte", button, "writeShort", ++transaction, "writeByte", mode);
        writeItem(data, slots.get(slot));
        return data;
    }

    private void read() {
        Reflect.call(channel, "runPendingTasks");
        for (Object packet = next(); packet != null; packet = next()) {
            String name = packet.getClass().getSimpleName();
            received.add(name);
            Object data = data();
            Reflect.call(packet, "b", data);
            bytes += number(data, "writerIndex");
            read(name, data);
        }
    }

    private Object next() {
        return Reflect.call(channel, "readOutbound");
    }

    private void read(String packet, Object data) {
        switch (packet) {
            case "PacketPlayOutOpenWindow":
                window = number(data, "readUnsignedByte");
                windowType = (String) Reflect.call(data, "c", 32);
                title = (String) Reflect.call(data, "c", 32767);
                size = number(data, "readUnsignedByte");
                slots.clear();
                properties.clear();
                break;
            case "PacketPlayOutCloseWindow":
                window = 0;
                windowType = null;
                slots.clear();
                cursor = null;
                break;
            case "PacketPlayOutWindowItems":
                readItems(data);
                break;
            case "PacketPlayOutSetSlot":
                readSlot(data);
                break;
            case "PacketPlayOutCustomPayload":
                ItemStack held = slots.get(FIRST_HOTBAR_SLOT);
                if ("MC|BOpen".equals(Reflect.call(data, "c", 20)) && held != null && held.getType() == Material.WRITTEN_BOOK) {
                    book = ((BookMeta) held.getItemMeta()).getPages();
                }
                break;
            case "PacketPlayOutWindowData":
                if (number(data, "readUnsignedByte") == window) {
                    properties.put(number(data, "readShort"), number(data, "readShort"));
                }
                break;
            default:
                break;
        }
    }

    private void readItems(Object data) {
        boolean isShown = number(data, "readUnsignedByte") == window;
        int count = number(data, "readShort");
        for (int slot = 0; slot < count; slot++) {
            ItemStack stack = readItem(data);
            if (isShown) {
                put(slot, stack);
            }
        }
    }

    private void readSlot(Object data) {
        int id = number(data, "readByte");
        int slot = number(data, "readShort");
        ItemStack stack = readItem(data);
        if (id == -1) {
            cursor = stack;
        } else if (id == window) {
            put(slot, stack);
        }
    }

    /**
     * Whenever an input changes, the client works out the result itself. No test uses items that make something.
     */
    private void put(int slot, ItemStack stack) {
        slots.put(slot, stack);
        if (inputSlots().contains(slot)) {
            slots.put(resultSlot(), null);
        }
    }

    private int resultSlot() {
        if ("minecraft:anvil".equals(windowType) || "minecraft:villager".equals(windowType)) {
            return 2;
        }
        return "minecraft:crafting_table".equals(windowType) ? 0 : NONE;
    }

    private List<Integer> inputSlots() {
        switch (resultSlot()) {
            case 0:
                return Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9);
            case 2:
                return Arrays.asList(0, 1);
            default:
                return Collections.emptyList();
        }
    }

    private static int number(Object data, String method) {
        return ((Number) Reflect.call(data, method)).intValue();
    }

    static void writeItem(Object data, ItemStack stack) {
        if (stack == null) {
            write(data, "writeShort", -1);
        } else {
            Reflect.call(data, "a", Reflect.callStatic(CRAFT_ITEM, "asNMSCopy", stack));
        }
    }

    private static ItemStack readItem(Object data) {
        Object stack = Reflect.call(data, "i");
        return stack == null ? null : (ItemStack) Reflect.callStatic(CRAFT_ITEM, "asBukkitCopy", stack);
    }
}
