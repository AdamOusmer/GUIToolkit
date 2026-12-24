package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Reads the answer to a prompt from the player's packets. Bukkit has no event for it.
 */
abstract class PacketPrompt extends ChannelInboundHandlerAdapter implements PromptProvider.OpenPrompt {

    private static final String SERVER_HANDLER = "packet_handler";

    private final Player player;
    private final Scheduler scheduler;
    private final PromptProvider.Listener listener;
    private final ChannelPipeline pipeline;
    private final String name = "guitoolkit-" + UUID.randomUUID();
    private boolean ended;

    PacketPrompt(Player player, Scheduler scheduler, PromptProvider.Listener listener) {
        this.player = player;
        this.scheduler = scheduler;
        this.listener = listener;
        this.pipeline = NmsPlayers.handle(player).playerConnection.networkManager.channel.pipeline();
    }

    /**
     * Runs on a network thread. Returns true to keep the packet from the server.
     */
    abstract boolean intercept(Object packet) throws IOException;

    abstract void display();

    /**
     * Shows the player what is really there again.
     */
    abstract void restore();

    final void show() {
        pipeline.addBefore(SERVER_HANDLER, name, this);
        display();
    }

    final void answer(String text) {
        scheduler.soon(() -> {
            if (!end()) {
                return;
            }
            if (text.isEmpty()) {
                listener.dismissed();
            } else {
                listener.answered(text);
            }
        });
    }

    final Player player() {
        return player;
    }

    @Override
    public final void close() {
        EntityPlayer handle = NmsPlayers.handle(player);
        if (end() && handle.activeContainer == handle.defaultContainer) {
            player.closeInventory();
        }
    }

    @Override
    public final void channelRead(ChannelHandlerContext context, Object packet) throws Exception {
        if (!intercept(packet)) {
            super.channelRead(context, packet);
        }
    }

    private boolean end() {
        if (ended) {
            return false;
        }
        ended = true;
        try {
            pipeline.remove(name);
        } catch (NoSuchElementException disconnected) {
            return true;
        }
        restore();
        return true;
    }
}
