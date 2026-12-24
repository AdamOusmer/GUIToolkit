package com.itsmavey.guitoolkit.spigot.server;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.java.JavaPluginLoader;
import org.junit.Assume;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * The real classes of the server jar, without a world, a network or a running server. Tests are skipped without the jar.
 */
final class RealServer {

    private static final Path JAR = Paths.get("..", "run", "spigot.jar");

    private final Object console;
    private final Server server;
    private final Object scheduler;
    private final Method heartbeat;
    private final Object world;
    private final Map<UUID, Object> playersById = new HashMap<>();
    private final List<RealPlayer> players = new ArrayList<>();
    private final List<LogRecord> logged = new ArrayList<>();
    private int tick;

    private RealServer() {
        Reflect.callStatic(Reflect.nms("DispenserRegistry"), "c");
        Reflect.nms("Enchantment");
        Reflect.nms("MobEffectList");
        console = Reflect.allocate(Reflect.nms("DedicatedServer"));
        server = (Server) Reflect.allocate(Reflect.craft("CraftServer"));
        scheduler = Reflect.create(Reflect.craft("scheduler.CraftScheduler"));
        heartbeat = Reflect.method(scheduler.getClass(), "mainThreadHeartbeat", int.class);
        world = world();
        Reflect.set(console, "serverThread", Thread.currentThread());
        Reflect.set(console, "primaryThread", Thread.currentThread());
        Reflect.set(console, "server", server);
        Reflect.set(console, "worlds", Collections.singletonList(world));
        Reflect.set(server, "console", console);
        Reflect.set(server, "scheduler", scheduler);
        Reflect.set(server, "logger", logger("server"));
        Reflect.set(server, "playerList", playerList());
        Reflect.set(server, "pluginManager", new SimplePluginManager(server, null));
        Reflect.setStatic(Bukkit.class, "server", server);
    }

    static RealServer start() {
        Assume.assumeTrue(Files.isRegularFile(JAR));
        HandlerList.unregisterAll();
        return new RealServer();
    }

    Plugin plugin() {
        PluginDescriptionFile description = new PluginDescriptionFile("Test", "1.0", "test.Main");
        JavaPluginLoader loader = new JavaPluginLoader(server);
        Logger logger = logger("plugin");
        return (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(), new Class<?>[]{Plugin.class}, (proxy, method, arguments) -> {
            switch (method.getName()) {
                case "getServer":
                    return server;
                case "getName":
                case "toString":
                    return description.getName();
                case "getDescription":
                    return description;
                case "getPluginLoader":
                    return loader;
                case "getLogger":
                    return logger;
                case "isEnabled":
                    return true;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == arguments[0];
                default:
                    throw new UnsupportedOperationException(method.toString());
            }
        });
    }

    RealPlayer join(String name) {
        RealPlayer player = new RealPlayer(console, server, world, name);
        players.add(player);
        playersById.put(player.bukkit().getUniqueId(), player.handle());
        return player;
    }

    void ticks(int count) {
        for (int passed = 0; passed < count; passed++) {
            tick++;
            Reflect.invoke(heartbeat, scheduler, tick);
            players.forEach(RealPlayer::tick);
        }
    }

    void discardPackets() {
        players.forEach(player -> player.client().discard());
    }

    /**
     * Everything the plugin or the server logged.
     */
    List<LogRecord> logged() {
        return logged;
    }

    private Object world() {
        Object created = Reflect.allocate(Reflect.nms("WorldServer"));
        Object data = Reflect.allocate(Reflect.nms("WorldData"));
        Reflect.call(data, "setGameType", Reflect.nms("WorldSettings$EnumGamemode").getEnumConstants()[1]);
        Reflect.set(created, "worldData", data);
        Reflect.set(created, "server", console);
        Object bukkit = Reflect.allocate(Reflect.craft("CraftWorld"));
        Reflect.set(bukkit, "world", created);
        Reflect.set(created, "world", bukkit);
        Object chunks = chunks(created);
        Reflect.set(created, "chunkProvider", chunks);
        Reflect.set(created, "chunkProviderServer", chunks);
        return created;
    }

    /**
     * One chunk of air at the origin.
     */
    private static Object chunks(Object world) {
        Object loaded = Reflect.create(Reflect.craft("util.LongObjectHashMap"));
        Reflect.call(loaded, "put", Reflect.callStatic(Reflect.craft("util.LongHash"), "toLong", 0, 0),
                Reflect.create(Reflect.nms("Chunk"), world, 0, 0));
        Object chunks = Reflect.allocate(Reflect.nms("ChunkProviderServer"));
        Reflect.set(chunks, "chunks", loaded);
        Reflect.set(chunks, "unloadQueue", Reflect.create(Reflect.craft("util.LongHashSet")));
        return chunks;
    }

    private Object playerList() {
        Object list = Reflect.allocate(Reflect.nms("DedicatedPlayerList"));
        Reflect.set(list, "server", console);
        Reflect.set(list, "j", playersById);
        Reflect.set(list, "operators", Reflect.create(Reflect.nms("OpList"), Paths.get("ops.json").toFile()));
        return list;
    }

    private Logger logger(String name) {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                logged.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return logger;
    }
}
