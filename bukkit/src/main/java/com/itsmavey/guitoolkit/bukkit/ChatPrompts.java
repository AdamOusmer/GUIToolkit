package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class ChatPrompts implements PromptProvider, Listener {

    private final Scheduler scheduler;
    private final Map<UUID, PromptProvider.Listener> pending = new ConcurrentHashMap<>();

    ChatPrompts(Scheduler scheduler) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    @Override
    public OpenPrompt open(Player player, Prompt prompt, PromptProvider.Listener listener) {
        player.closeInventory();
        if (!prompt.message().isEmpty()) {
            player.sendMessage(prompt.message().toArray(new String[0]));
        }
        UUID id = player.getUniqueId();
        pending.put(id, listener);
        return () -> pending.remove(id, listener);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    void onChat(AsyncPlayerChatEvent event) {
        PromptProvider.Listener listener = pending.remove(event.getPlayer().getUniqueId());
        if (listener == null) {
            return;
        }
        event.setCancelled(true);
        String text = event.getMessage();
        scheduler.soon(() -> listener.answered(text));
    }
}
