package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.testing.TestServer;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BukkitItemsTest {

    private final FakeItemTags tags = new FakeItemTags();
    private final BukkitItems items = new BukkitItems(tags);

    @Before
    public void installTheTestServer() {
        TestServer.install();
    }

    @Test
    public void rendersTheNameAndLore() {
        Item item = Item.of(Material.STONE, "A name", "line one", "line two");
        ItemStack stack = items.render(item);
        assertEquals("§fA name", stack.getItemMeta().getDisplayName());
        assertEquals(2, stack.getItemMeta().getLore().size());
    }

    @Test
    public void leavesTheLoreUntouchedWhenNoneWasSet() {
        Item item = Item.of(Material.STONE).name("A name");
        ItemStack stack = items.render(item);
        assertNull(stack.getItemMeta().getLore());
    }

    @Test
    public void refusesABlockWithoutAnItemByName() {
        RuntimeException failure = expectFailure(IllegalArgumentException.class, () -> items.render(Item.of(Material.REDSTONE_TORCH_OFF)));

        assertEquals("REDSTONE_TORCH_OFF exists only as a block, so no slot can show it", failure.getMessage());
    }

    @Test
    public void rendersEnchantmentsAsUnsafe() {
        Item item = Item.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 5);
        ItemStack stack = items.render(item);
        assertEquals(5, stack.getItemMeta().getEnchantLevel(Enchantment.DAMAGE_ALL));
    }

    @Test
    public void rendersFlags() {
        Item item = Item.of(Material.POTION).flags(ItemFlag.HIDE_ENCHANTS);
        ItemStack stack = items.render(item);
        assertTrue(stack.getItemMeta().hasItemFlag(ItemFlag.HIDE_ENCHANTS));
    }

    @Test
    public void rendersUnbreakableOnlyWhenAsked() {
        ItemStack unbreakable = items.render(Item.of(Material.STONE).unbreakable(true));
        ItemStack breakable = items.render(Item.of(Material.STONE));
        assertTrue(unbreakable.getItemMeta().spigot().isUnbreakable());
        assertFalse(breakable.getItemMeta().spigot().isUnbreakable());
    }

    @Test
    public void setsTheSkullOwnerForAPlayerName() {
        Item item = Item.head(Skull.player("Notch"));
        ItemStack stack = items.render(item);
        assertEquals("Notch", ((SkullMeta) stack.getItemMeta()).getOwner());
    }

    @Test
    public void doesNotSetTheSkullOwnerForAPlayerId() {
        Item item = Item.head(Skull.player(UUID.randomUUID()));
        ItemStack stack = items.render(item);
        assertFalse(((SkullMeta) stack.getItemMeta()).hasOwner());
    }

    @Test
    public void appliesTheTextureInsteadOfTheOwnerForATexturedSkull() {
        Skull skull = Skull.texture(encodedTexture());
        Item item = Item.head(skull);
        ItemStack stack = items.render(item);
        assertFalse(((SkullMeta) stack.getItemMeta()).hasOwner());
        assertEquals(skull.texture().get(), tags.texture(stack).get());
    }

    @Test
    public void mergesRawNbt() {
        Item item = Item.of(Material.STONE).nbt("{Foo:1}");
        ItemStack stack = items.render(item);
        assertEquals("{Foo:1}", tags.mergedNbt(stack));
    }

    @Test
    public void writesAndReadsBackCustomTags() {
        Item item = Item.of(Material.STONE).tag("score", 7);
        ItemStack stack = items.render(item);
        assertEquals(7, items.tag(stack, "score").get());
    }

    @Test
    public void glowsWhenAskedAndThereIsNoRealEnchantment() {
        ItemStack stack = items.render(Item.of(Material.STONE).glow(true));
        assertTrue(tags.wasGlowed(stack));
    }

    @Test
    public void doesNotGlowWhenAlreadyEnchanted() {
        ItemStack stack = items.render(Item.of(Material.DIAMOND_SWORD).glow(true).enchant(Enchantment.DAMAGE_ALL, 1));
        assertFalse(tags.wasGlowed(stack));
    }

    @Test
    public void returnsAirAsIsWithoutTouchingMeta() {
        ItemStack stack = items.render(Item.of(Material.AIR));
        assertEquals(Material.AIR, stack.getType());
        assertFalse(tags.wasGlowed(stack));
    }

    private static String encodedTexture() {
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/abc\"}}}";
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
