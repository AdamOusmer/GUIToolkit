package com.itsmavey.guitoolkit.item;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * The face of a player head: either a known texture or the player whose skin should be looked up.
 */
public final class Skull {

    private static final String TEXTURE_HOST = "textures.minecraft.net/texture/";
    private static final Pattern PLAYER_NAME = Pattern.compile("\\w{1,16}");
    private static final Pattern PLAYER_ID = Pattern.compile("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");
    private static final Pattern TEXTURE_HASH = Pattern.compile("[0-9a-fA-F]{33,64}");
    private static final Pattern TEXTURE_URL = Pattern.compile("https?://" + Pattern.quote(TEXTURE_HOST) + "[0-9a-fA-F]+");

    private final String owner;
    private final String texture;

    private Skull(String owner, String texture) {
        this.owner = owner;
        this.texture = texture;
    }

    public static Skull player(String name) {
        if (!PLAYER_NAME.matcher(Objects.requireNonNull(name, "name")).matches()) {
            throw new IllegalArgumentException("Not a player name: " + name);
        }
        return new Skull(name, null);
    }

    public static Skull player(UUID id) {
        return new Skull(Objects.requireNonNull(id, "id").toString(), null);
    }

    public static Skull texture(String base64) {
        if (!isTexture(Objects.requireNonNull(base64, "base64"))) {
            throw new IllegalArgumentException("Not a base64 skin texture: " + base64);
        }
        return new Skull(null, base64);
    }

    public static Skull url(String textureUrl) {
        if (!TEXTURE_URL.matcher(Objects.requireNonNull(textureUrl, "textureUrl")).matches()) {
            throw new IllegalArgumentException("Not a " + TEXTURE_HOST + " address: " + textureUrl);
        }
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + textureUrl + "\"}}}";
        return new Skull(null, Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
    }

    public static Optional<Skull> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String value = text.trim();
        if (PLAYER_NAME.matcher(value).matches()) {
            return Optional.of(player(value));
        }
        if (isPlayerId(value)) {
            return Optional.of(player(UUID.fromString(value)));
        }
        if (TEXTURE_URL.matcher(value).matches()) {
            return Optional.of(url(value));
        }
        if (TEXTURE_HASH.matcher(value).matches()) {
            return Optional.of(url("http://" + TEXTURE_HOST + value));
        }
        return isTexture(value) ? Optional.of(texture(value)) : Optional.empty();
    }

    public static boolean isPlayerId(String owner) {
        return PLAYER_ID.matcher(owner).matches();
    }

    public Optional<String> owner() {
        return Optional.ofNullable(owner);
    }

    public Optional<String> texture() {
        return Optional.ofNullable(texture);
    }

    private static boolean isTexture(String base64) {
        try {
            return new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8).contains(TEXTURE_HOST);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
