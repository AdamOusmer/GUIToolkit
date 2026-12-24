package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayInUpdateSign;
import net.minecraft.server.v1_8_R3.PacketPlayOutOpenSignEditor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Arrays;

/**
 * Opens the sign editor on a sign only this player's client knows about, too far above or below to be seen.
 */
final class SignPrompt extends PacketPrompt {

    private static final int BOTTOM = 0;
    private static final int TOP = 255;

    private final Prompt prompt;
    private final Location location;
    private final BlockPosition position;

    SignPrompt(Player player, Scheduler scheduler, Prompt prompt, PromptProvider.Listener listener) {
        super(player, scheduler, listener);
        this.prompt = prompt;
        this.location = player.getLocation();
        location.setY(location.getY() < TOP / 2 ? TOP : BOTTOM);
        this.position = new BlockPosition(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    @Override
    void display() {
        player().sendBlockChange(location, Material.SIGN_POST, (byte) 0);
        player().sendSignChange(location, SignLines.initial(prompt));
        NmsPlayers.handle(player()).playerConnection.sendPacket(new PacketPlayOutOpenSignEditor(position));
    }

    @Override
    boolean intercept(Object packet) {
        if (!(packet instanceof PacketPlayInUpdateSign)) {
            return false;
        }
        PacketPlayInUpdateSign update = (PacketPlayInUpdateSign) packet;
        if (!position.equals(update.a())) {
            return false;
        }
        answer(SignLines.answer(prompt, Arrays.stream(update.b()).map(IChatBaseComponent::c).toArray(String[]::new)));
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    void restore() {
        Block block = location.getBlock();
        player().sendBlockChange(location, block.getType(), block.getData());
    }
}
