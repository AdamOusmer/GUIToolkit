package com.itsmavey.guitoolkit.testing;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentTarget;
import org.bukkit.enchantments.EnchantmentWrapper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * The parts of a server that item stacks need. Bukkit accepts one server per JVM, so it is installed once.
 */
public final class TestServer {

    private static final List<Player> PLAYERS = new ArrayList<>();
    private static final List<String> COMMANDS = new ArrayList<>();
    private static boolean installed;

    private TestServer() {
    }

    /**
     * Commands the console ran since the last {@link TestMenus} was created.
     */
    public static List<String> consoleCommands() {
        return COMMANDS;
    }

    static void reset() {
        PLAYERS.clear();
        COMMANDS.clear();
    }

    static void join(Player player) {
        PLAYERS.add(player);
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        Bukkit.setServer(Stub.of(Server.class, new TestServer()));
        registerEnchantments();
    }

    public Player getPlayerExact(String name) {
        return PLAYERS.stream().filter(player -> player.getName().equals(name)).findFirst().orElse(null);
    }

    public Player getPlayer(UUID id) {
        return PLAYERS.stream().filter(player -> player.isOnline() && player.getUniqueId().equals(id)).findFirst().orElse(null);
    }

    public Collection<? extends Player> getOnlinePlayers() {
        return PLAYERS;
    }

    public ConsoleCommandSender getConsoleSender() {
        return Stub.of(ConsoleCommandSender.class, this);
    }

    public boolean dispatchCommand(CommandSender sender, String command) {
        return COMMANDS.add(command);
    }

    public ItemFactory getItemFactory() {
        return Stub.of(ItemFactory.class, new Items());
    }

    public Logger getLogger() {
        return Logger.getLogger("TestServer");
    }

    public String getName() {
        return "TestServer";
    }

    public String getVersion() {
        return "test";
    }

    public String getBukkitVersion() {
        return "1.8.8-R0.1-SNAPSHOT";
    }

    private static void registerEnchantments() {
        for (Field field : Enchantment.class.getFields()) {
            try {
                Object constant = field.get(null);
                if (constant instanceof EnchantmentWrapper) {
                    Enchantment.registerEnchantment(new TestEnchantment(((EnchantmentWrapper) constant).getId(), field.getName()));
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static final class Items {

        public Color getDefaultLeatherColor() {
            return Color.fromRGB(0xA06540);
        }

        public ItemMeta getItemMeta(Material material) {
            return TestMeta.of(material);
        }

        public boolean isApplicable(ItemMeta meta, Material material) {
            return true;
        }

        public boolean isApplicable(ItemMeta meta, ItemStack stack) {
            return true;
        }

        public boolean equals(ItemMeta first, ItemMeta second) {
            return TestMeta.same(first, second);
        }

        public ItemMeta asMetaFor(ItemMeta meta, ItemStack stack) {
            return TestMeta.convert(meta, stack.getType());
        }

        public ItemMeta asMetaFor(ItemMeta meta, Material material) {
            return TestMeta.convert(meta, material);
        }
    }

    private static final class TestEnchantment extends Enchantment {

        private final String name;

        private TestEnchantment(int id, String name) {
            super(id);
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getMaxLevel() {
            return 5;
        }

        @Override
        public int getStartLevel() {
            return 1;
        }

        @Override
        public EnchantmentTarget getItemTarget() {
            return EnchantmentTarget.ALL;
        }

        @Override
        public boolean conflictsWith(Enchantment other) {
            return false;
        }

        @Override
        public boolean canEnchantItem(ItemStack item) {
            return true;
        }
    }
}
