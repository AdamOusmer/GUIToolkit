package com.itsmavey.guitoolkit.spigot.server;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * A player of the real server whose client is a {@link FakeClient}.
 */
final class RealPlayer {

    private final Method sendChanges = Reflect.method(Reflect.nms("Container"), "b");
    private final Method staysOpen = Reflect.method(Reflect.nms("Container"), "a", Reflect.nms("EntityHuman"));
    private final Field activeContainer = Reflect.field(Reflect.nms("EntityHuman"), "activeContainer", false);
    private final Object handle;
    private final Player bukkit;
    private final FakeClient client;

    RealPlayer(Object console, Server server, Object world, String name) {
        UUID id = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        handle = Reflect.allocate(Reflect.nms("EntityPlayer"));
        Reflect.set(handle, "world", world);
        Reflect.set(handle, "uniqueID", id);
        Reflect.set(handle, "bH", Reflect.create(Reflect.type("com.mojang.authlib.GameProfile"), id, name));
        Reflect.set(handle, "playerInteractManager", Reflect.create(Reflect.nms("PlayerInteractManager"), world));
        Object inventory = Reflect.create(Reflect.nms("PlayerInventory"), handle);
        Reflect.set(handle, "inventory", inventory);
        Object defaultContainer = Reflect.create(Reflect.nms("ContainerPlayer"), inventory, true, handle);
        Reflect.set(handle, "defaultContainer", defaultContainer);
        Reflect.set(handle, "activeContainer", defaultContainer);
        bukkit = (Player) Reflect.create(Reflect.craft("entity.CraftPlayer"), server, handle);
        Reflect.set(handle, "bukkitEntity", bukkit);
        client = new FakeClient(console, handle);
        Reflect.call(handle, "syncInventory");
    }

    /**
     * What the server does with a player's window every tick.
     */
    void tick() {
        Object container = activeContainer();
        Reflect.invoke(sendChanges, container);
        if (!(Boolean) Reflect.invoke(staysOpen, container, handle)) {
            bukkit.closeInventory();
        }
    }

    private Object activeContainer() {
        try {
            return activeContainer.get(handle);
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    Object handle() {
        return handle;
    }

    Player bukkit() {
        return bukkit;
    }

    FakeClient client() {
        return client;
    }
}
