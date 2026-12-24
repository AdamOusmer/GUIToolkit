package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.state.Subscription;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;

final class BukkitScheduler implements Scheduler {

    private static final Subscription NOTHING = () -> {
    };

    private final Plugin plugin;

    BukkitScheduler(Plugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    @Override
    public boolean isMainThread() {
        return Bukkit.isPrimaryThread();
    }

    @Override
    public void soon(Runnable task) {
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    @Override
    public Subscription later(int ticks, Runnable task) {
        if (!plugin.isEnabled()) {
            return NOTHING;
        }
        BukkitTask scheduled = Bukkit.getScheduler().runTaskLater(plugin, task, ticks);
        return scheduled::cancel;
    }

    @Override
    public Subscription everyTick(Runnable task) {
        BukkitTask scheduled = Bukkit.getScheduler().runTaskTimer(plugin, task, 1, 1);
        return scheduled::cancel;
    }

    @Override
    public void async(Runnable task) {
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        }
    }
}
