package com.itsmavey.guitoolkit.spigot.server;

import com.google.common.base.Ticker;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.SkinSource;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ItemsOnTheServerTest extends ServerTest {

    @Test
    public void namesLoreAndEnchantmentsReachTheStack() {
        ItemStack stack = menus.stack(Item.of(Material.DIAMOND_SWORD, "&6Sword", "&7Line").enchant(Enchantment.DAMAGE_ALL, 7)
                .flags(ItemFlag.HIDE_ENCHANTS).unbreakable(true));

        assertEquals("§6Sword", stack.getItemMeta().getDisplayName());
        assertEquals(Collections.singletonList("§7Line"), stack.getItemMeta().getLore());
        assertEquals(7, stack.getEnchantmentLevel(Enchantment.DAMAGE_ALL));
        assertTrue(stack.getItemMeta().hasItemFlag(ItemFlag.HIDE_ENCHANTS));
        assertTrue(stack.getItemMeta().spigot().isUnbreakable());
    }

    @Test(expected = IllegalArgumentException.class)
    public void aBlockWithoutAnItemIsRefused() {
        menus.stack(Item.of(Material.REDSTONE_TORCH_OFF));
    }

    @Test
    public void tagsAreReadBackAsTheyWereWritten() {
        ItemStack stack = menus.stack(Item.of(Material.STONE, "&aNamed").tag("text", "a").tag("count", 5).tag("rate", 0.5)
                .tag("yes", true).tag("lines", Arrays.asList("a", "b")));

        assertEquals(Optional.of("a"), menus.tag(stack, "text"));
        assertEquals(Optional.of(5L), menus.tag(stack, "count"));
        assertEquals(Optional.of(0.5), menus.tag(stack, "rate"));
        assertEquals(Optional.of(true), menus.tag(stack, "yes"));
        assertEquals(Optional.of(Arrays.asList("a", "b")), menus.tag(stack, "lines"));
        assertFalse(menus.tag(stack, "none").isPresent());
        assertFalse(menus.tag(new ItemStack(Material.AIR), "text").isPresent());
        assertEquals("§aNamed", stack.getItemMeta().getDisplayName());
    }

    @Test
    public void aBigDecimalTagKeepsItsDecimals() {
        ItemStack stack = menus.stack(Item.of(Material.STONE).tag("price", new BigDecimal("1.5")));

        assertEquals(Optional.of(1.5), menus.tag(stack, "price"));
    }

    @Test
    public void aTextureEndsUpOnTheHead() {
        String texture = Skull.url("http://textures.minecraft.net/texture/abc123").texture().orElseThrow(AssertionError::new);

        ItemStack head = menus.stack(Item.head(Skull.texture(texture), "&eHead"));

        assertEquals(Optional.of(texture), menus.texture(head));
        assertEquals(3, head.getDurability());
        assertEquals("§eHead", head.getItemMeta().getDisplayName());
    }

    @Test
    public void rawNbtFillsWhatTheItemDoesNotSay() {
        ItemStack stack = menus.stack(Item.of(Material.DIAMOND_PICKAXE, "&aPick")
                .nbt("{CanDestroy:[\"minecraft:stone\"],display:{Name:\"x\"}}"));

        assertEquals("§aPick", stack.getItemMeta().getDisplayName());
        assertTrue(Reflect.call(Reflect.callStatic(Reflect.craft("inventory.CraftItemStack"), "asNMSCopy", stack), "getTag")
                .toString().contains("CanDestroy"));
    }

    @Test
    public void aGlowingItemHasNoRealEnchantment() {
        ItemStack stack = menus.stack(Item.of(Material.STONE).glow(true));

        assertTrue(stack.getEnchantments().isEmpty());
        assertTrue(stack.getItemMeta().hasItemFlag(ItemFlag.HIDE_ENCHANTS));
        assertTrue(Reflect.call(Reflect.callStatic(Reflect.craft("inventory.CraftItemStack"), "asNMSCopy", stack), "getTag")
                .toString().contains("ench:"));
    }

    @Test
    public void theHeadOfAnOnlinePlayerWearsTheirSkin() {
        String texture = Skull.url("http://textures.minecraft.net/texture/abc123").texture().orElseThrow(AssertionError::new);
        dressAlex(texture);

        open(Menu.chest(1, "Players", view -> view.item(0, 0, Item.head(Skull.player(alex.bukkit().getUniqueId()), "&eAlex"))));

        assertEquals(Optional.of(texture), menus.texture(alex.bukkit().getOpenInventory().getTopInventory().getItem(0)));
    }

    @Test
    public void aSkinInConstantUseIsLookedUpAgainAfterAnHour() {
        Clock clock = new Clock();
        SkinSource skins = (SkinSource) Reflect.create(Reflect.type("com.itsmavey.guitoolkit.v1_8_R3.NmsSkinSource"), clock);
        String id = alex.bukkit().getUniqueId().toString();
        dressAlex("old");
        assertEquals("old", skins.textureOf(id).get());
        dressAlex("new");

        clock.passMinutes(40);
        assertEquals("old", skins.textureOf(id).get());
        clock.passMinutes(40);
        assertEquals("new", skins.textureOf(id).get());
    }

    private void dressAlex(String texture) {
        Object properties = Reflect.call(Reflect.call(alex.handle(), "getProfile"), "getProperties");
        Reflect.call(properties, "removeAll", "textures");
        Reflect.call(properties, "put", "textures",
                Reflect.create(Reflect.type("com.mojang.authlib.properties.Property"), "textures", texture));
    }

    private static final class Clock extends Ticker {

        private long nanos;

        void passMinutes(int minutes) {
            nanos += TimeUnit.MINUTES.toNanos(minutes);
        }

        @Override
        public long read() {
            return nanos;
        }
    }
}
