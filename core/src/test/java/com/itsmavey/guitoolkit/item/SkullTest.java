package com.itsmavey.guitoolkit.item;

import org.junit.Test;

import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SkullTest {

    private static final String HASH = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    public void playerByNameAcceptsAnOrdinaryUsername() {
        Skull skull = Skull.player("Steve");

        assertEquals("Steve", skull.owner().get());
        assertFalse(skull.texture().isPresent());
    }

    @Test
    public void playerByNameRejectsCharactersOutsideAWordOrAnExcessiveLength() {
        expectFailure(IllegalArgumentException.class, () -> Skull.player("Mr Steve"));

        expectFailure(IllegalArgumentException.class, () -> Skull.player("ThisNameIsWayTooLongForMinecraft"));
    }

    @Test
    public void playerByUuidStoresItsStringForm() {
        UUID id = UUID.randomUUID();
        Skull skull = Skull.player(id);

        assertEquals(id.toString(), skull.owner().get());
    }

    @Test
    public void urlAcceptsOnlyTheMinecraftTextureHost() {
        Skull skull = Skull.url("http://textures.minecraft.net/texture/" + HASH);

        assertFalse(skull.owner().isPresent());
        assertTrue(skull.texture().isPresent());

        expectFailure(IllegalArgumentException.class, () -> Skull.url("http://example.com/texture/" + HASH));

        expectFailure(IllegalArgumentException.class, () -> Skull.url("http://textures.minecraft.net/texture/not-hex"));
    }

    @Test
    public void textureAcceptsOnlyBase64ThatDecodesToATextureUrl() {
        String encoded = Skull.url("http://textures.minecraft.net/texture/" + HASH).texture().get();

        Skull skull = Skull.texture(encoded);
        assertEquals(encoded, skull.texture().get());
        assertFalse(skull.owner().isPresent());
    }

    @Test
    public void textureRejectsBase64ThatDoesNotDecodeToATextureUrl() {
        String withoutHost = Base64.getEncoder().encodeToString("hello world".getBytes(StandardCharsets.UTF_8));

        expectFailure(IllegalArgumentException.class, () -> Skull.texture(withoutHost));
    }

    @Test
    public void textureRejectsTextThatIsNotBase64AtAll() {
        expectFailure(IllegalArgumentException.class, () -> Skull.texture("not valid base64 !!!"));
    }

    @Test
    public void parseRecognizesAPlayerName() {
        Optional<Skull> skull = Skull.parse("Steve");

        assertEquals("Steve", skull.get().owner().get());
    }

    @Test
    public void parseRecognizesAPlayerId() {
        UUID id = UUID.randomUUID();
        Optional<Skull> skull = Skull.parse(id.toString());

        assertEquals(id.toString(), skull.get().owner().get());
    }

    @Test
    public void parseRecognizesATextureUrl() {
        Optional<Skull> skull = Skull.parse("http://textures.minecraft.net/texture/" + HASH);

        assertTrue(skull.get().texture().isPresent());
    }

    @Test
    public void parseRecognizesARawTextureHashAndTurnsItIntoAUrl() {
        Optional<Skull> skull = Skull.parse(HASH);

        assertEquals(Skull.url("http://textures.minecraft.net/texture/" + HASH).texture(), skull.get().texture());
    }

    @Test
    public void parseRecognizesARawBase64Texture() {
        String encoded = Skull.url("http://textures.minecraft.net/texture/" + HASH).texture().get();

        Optional<Skull> skull = Skull.parse(encoded);

        assertEquals(encoded, skull.get().texture().get());
    }

    @Test
    public void parseReturnsEmptyForUnrecognizedTextAndForNull() {
        assertFalse(Skull.parse("not a skull at all!!").isPresent());
        assertFalse(Skull.parse(null).isPresent());
    }

    @Test
    public void parseDoesNotTakeAPlayerIdWithoutDashesForATexture() {
        String id = UUID.randomUUID().toString().replace("-", "");

        assertFalse(Skull.parse(id).isPresent());
    }

    @Test
    public void isPlayerIdTellsAnIdFromAName() {
        assertTrue(Skull.isPlayerId(UUID.randomUUID().toString()));
        assertFalse(Skull.isPlayerId("Steve"));
    }
}
