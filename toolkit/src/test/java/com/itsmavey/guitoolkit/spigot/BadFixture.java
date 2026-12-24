package com.itsmavey.guitoolkit.spigot;

import com.itsmavey.guitoolkit.bukkit.ServerVersion;
import org.bukkit.Bukkit;

/**
 * Used by {@link ModuleBoundariesTest} to prove the checker rejects a class that uses a forbidden package and calls a
 * static method on {@code org.bukkit.Bukkit}.
 */
final class BadFixture {

    ServerVersion version;

    Object onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }
}
