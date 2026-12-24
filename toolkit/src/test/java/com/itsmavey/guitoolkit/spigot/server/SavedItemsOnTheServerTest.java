package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.config.ItemCodec;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class SavedItemsOnTheServerTest extends ServerTest {

    private static final FireworkEffect EFFECT = FireworkEffect.builder().with(FireworkEffect.Type.STAR)
            .withColor(Color.RED).withFade(Color.BLUE).trail(true).build();

    @Test
    public void everyKindOfItemComesBackTheSame() {
        assertSurvives(Item.of(Material.STONE));
        assertSurvives(Item.of(Material.WOOL, 14, "&cWool", "&7One", "", "Two").amount(32));
        assertSurvives(Item.of(Material.DIAMOND_SWORD).unbreakable(true).enchant(Enchantment.DAMAGE_ALL, 7).flags(ItemFlag.HIDE_ENCHANTS));
        assertSurvives(Item.of(Material.LEATHER_BOOTS).meta(LeatherArmorMeta.class, meta -> meta.setColor(Color.fromRGB(0x00000F))));
        assertSurvives(Item.of(Material.ENCHANTED_BOOK).meta(EnchantmentStorageMeta.class, meta ->
                meta.addStoredEnchant(Enchantment.DAMAGE_ALL, 5, true)));
        assertSurvives(Item.of(Material.BANNER, 1).meta(BannerMeta.class, meta -> {
            meta.setBaseColor(DyeColor.RED);
            meta.setPatterns(Arrays.asList(new Pattern(DyeColor.WHITE, PatternType.CROSS),
                    new Pattern(DyeColor.BLACK, PatternType.BORDER)));
        }));
        assertSurvives(Item.of(Material.WRITTEN_BOOK).meta(BookMeta.class, meta -> {
            meta.setTitle("Title");
            meta.setAuthor("Author");
            meta.setPages(Arrays.asList("One", "§6Two\nlines"));
        }));
        assertSurvives(Item.of(Material.BOOK_AND_QUILL).meta(BookMeta.class, meta -> meta.setPages("Draft &a")));
        assertSurvives(Item.of(Material.FIREWORK).meta(FireworkMeta.class, meta -> {
            meta.setPower(3);
            meta.addEffect(EFFECT);
        }));
        assertSurvives(Item.of(Material.FIREWORK_CHARGE).meta(FireworkEffectMeta.class, meta -> meta.setEffect(EFFECT)));
        assertSurvives(Item.of(Material.POTION, 8193).meta(PotionMeta.class, meta ->
                meta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 605, 1), true)));
        assertSurvives(Item.head(Skull.player("Notch"), "&eHead"));
    }

    private void assertSurvives(Item item) {
        ItemCodec codec = new ItemCodec(menus);
        ItemStack stack = menus.stack(item);
        YamlConfiguration written = new YamlConfiguration();
        codec.write(stack, written);
        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.loadFromString(written.saveToString());
        } catch (InvalidConfigurationException e) {
            throw new AssertionError(e);
        }
        assertEquals(stack, menus.stack(codec.read(loaded)));
    }
}
