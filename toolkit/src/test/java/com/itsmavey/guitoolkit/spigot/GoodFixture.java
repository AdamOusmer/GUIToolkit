package com.itsmavey.guitoolkit.spigot;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * Used by {@link ModuleBoundariesTest} to prove the checker accepts a class that only uses allowed packages.
 */
final class GoodFixture {

    private final List<Player> players;

    GoodFixture(List<Player> players) {
        this.players = players;
    }

    int count() {
        return players.size();
    }
}
