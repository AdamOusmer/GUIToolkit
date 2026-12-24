package com.itsmavey.guitoolkit.testing;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * A player whose window opens and closes in the same order as on a 1.8.8 server: the close event comes first, then the
 * item on the cursor is dropped, then the next window opens.
 */
public final class TestPlayer {

    private final Player handle = Stub.of(Player.class, new Behaviour());
    private final String name;
    private final UUID id;
    private final PlayerInventory inventory = TestInventory.player();
    private final World world = Stub.of(World.class, new Ground());
    private final List<ItemStack> dropped = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private final List<String> commands = new ArrayList<>();
    private final List<Sound> sounds = new ArrayList<>();
    private final Set<String> permissions = new HashSet<>();
    private List<String> book = Collections.emptyList();
    private final Runnable onClosed;
    private ItemStack cursor;
    private TestWindow window;
    private InventoryType otherInventory;
    private boolean online = true;

    TestPlayer(String name, Runnable onClosed) {
        this.name = name;
        this.id = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        this.onClosed = onClosed;
    }

    public Player handle() {
        return handle;
    }

    /**
     * The window on screen, or null.
     */
    public TestWindow window() {
        return window;
    }

    public ItemStack cursor() {
        return cursor;
    }

    public TestPlayer cursor(ItemStack stack) {
        cursor = stack;
        return this;
    }

    public PlayerInventory inventory() {
        return inventory;
    }

    public List<ItemStack> dropped() {
        return dropped;
    }

    public List<String> messages() {
        return messages;
    }

    public List<String> commands() {
        return commands;
    }

    public List<Sound> sounds() {
        return sounds;
    }

    /**
     * The pages of the last book the player was shown.
     */
    public List<String> book() {
        return book;
    }

    public TestPlayer permit(String permission) {
        permissions.add(permission);
        return this;
    }

    /**
     * Total number of items of a material in the inventory, on the cursor and on the ground.
     */
    public int count(Material material) {
        int count = 0;
        List<ItemStack> all = new ArrayList<>(Arrays.asList(inventory.getContents()));
        all.addAll(dropped);
        all.add(cursor);
        for (ItemStack stack : all) {
            count += stack != null && stack.getType() == material ? stack.getAmount() : 0;
        }
        return count;
    }

    void read(List<String> pages) {
        book = pages;
    }

    /**
     * Closes whatever is open, as when the player presses escape.
     */
    public void close() {
        if (window == null && otherInventory == null) {
            return;
        }
        onClosed.run();
        if (cursor != null) {
            dropped.add(cursor);
            cursor = null;
        }
        window = null;
        otherInventory = null;
    }

    /**
     * Opens an inventory that belongs to another plugin or the game.
     */
    public void openOther(InventoryType type) {
        close();
        otherInventory = type;
    }

    void replace(TestWindow next) {
        window = next;
    }

    void online(boolean online) {
        this.online = online;
    }

    private final class Behaviour {

        public UUID getUniqueId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public Server getServer() {
            return Bukkit.getServer();
        }

        public boolean isOnline() {
            return online;
        }

        public boolean isDead() {
            return false;
        }

        public PlayerInventory getInventory() {
            return inventory;
        }

        public ItemStack getItemOnCursor() {
            return cursor;
        }

        public void setItemOnCursor(ItemStack stack) {
            cursor = stack == null ? null : stack.clone();
        }

        public InventoryView getOpenInventory() {
            return new View();
        }

        public void closeInventory() {
            close();
        }

        public void updateInventory() {
        }

        public void sendMessage(String message) {
            messages.add(message);
        }

        public void sendMessage(String[] lines) {
            messages.addAll(Arrays.asList(lines));
        }

        public boolean hasPermission(String permission) {
            return permissions.contains(permission);
        }

        public boolean performCommand(String command) {
            commands.add(command);
            return true;
        }

        public void chat(String message) {
            commands.add(message);
        }

        public void playSound(Location location, Sound sound, float volume, float pitch) {
            sounds.add(sound);
        }

        public World getWorld() {
            return world;
        }

        public Location getLocation() {
            return new Location(world, 0, 64, 0);
        }

        public Location getEyeLocation() {
            return new Location(world, 0, 65.6, 0);
        }
    }

    private final class Ground {

        public Item dropItem(Location location, ItemStack stack) {
            dropped.add(stack);
            return Stub.of(Item.class, new Object() {
                public void setVelocity(Vector velocity) {
                }
            });
        }

        public String getName() {
            return "world";
        }
    }

    private final class View extends InventoryView {

        @Override
        public Inventory getTopInventory() {
            return TestInventory.chest(54);
        }

        @Override
        public Inventory getBottomInventory() {
            return inventory;
        }

        @Override
        public HumanEntity getPlayer() {
            return handle;
        }

        @Override
        public InventoryType getType() {
            return window != null ? InventoryType.CHEST : otherInventory != null ? otherInventory : InventoryType.CRAFTING;
        }
    }
}
