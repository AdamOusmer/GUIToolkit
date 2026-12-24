package com.itsmavey.guitoolkit.v1_8_R3;

import com.google.common.base.Ticker;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.SkinSource;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.TileEntitySkull;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

final class NmsSkinSource implements SkinSource {

    private final Cache<String, State<String>> textures;

    NmsSkinSource(Ticker clock) {
        this.textures = CacheBuilder.newBuilder().expireAfterWrite(1, TimeUnit.HOURS).ticker(clock).build();
    }

    @Override
    public State<String> textureOf(String owner) {
        State<String> texture = textures.getIfPresent(owner);
        if (texture == null) {
            texture = profileOf(owner).map(NmsSkinSource::textureOf).orElseGet(() -> State.of(null));
            textures.put(owner, texture);
        }
        return texture;
    }

    private static State<String> textureOf(GameProfile profile) {
        String known = textureIn(profile);
        MutableState<String> texture = State.of(known);
        if (known == null) {
            TileEntitySkull.b(profile, completed -> {
                texture.set(textureIn(completed));
                return true;
            });
        }
        return texture;
    }

    private static Optional<GameProfile> profileOf(String owner) {
        boolean isId = Skull.isPlayerId(owner);
        Player online = isId ? Bukkit.getPlayer(UUID.fromString(owner)) : Bukkit.getPlayerExact(owner);
        if (online != null) {
            return Optional.of(NmsPlayers.handle(online).getProfile());
        }
        return isId
                ? Optional.ofNullable(MinecraftServer.getServer().getUserCache().a(UUID.fromString(owner)))
                : Optional.of(new GameProfile(null, owner));
    }

    private static String textureIn(GameProfile profile) {
        return profile.getProperties().get("textures").stream().findFirst().map(Property::getValue).orElse(null);
    }
}
