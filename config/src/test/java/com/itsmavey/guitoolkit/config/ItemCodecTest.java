package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.testing.TestMenus;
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
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ItemCodecTest {

    private static final FireworkEffect EFFECT = FireworkEffect.builder().with(FireworkEffect.Type.STAR)
            .withColor(Color.RED).withFade(Color.BLUE).flicker(true).build();

    private final TestMenus toolkit = new TestMenus();
    private final ItemCodec codec = new ItemCodec(toolkit.menus());

    @Test
    public void savedItemsComeBackTheSame() {
        assertSurvives(Item.of(Material.STONE));
        assertSurvives(Item.of(Material.WOOL, 14).amount(32));
        assertSurvives(Item.of(Material.DIAMOND_SWORD, "&6Sword", "&7Line", "", "&7Line").unbreakable(true)
                .enchant(Enchantment.DAMAGE_ALL, 7).enchant(Enchantment.DURABILITY, 1)
                .flags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES));
        assertSurvives(Item.of(Material.LEATHER_BOOTS).meta(LeatherArmorMeta.class, meta -> meta.setColor(Color.fromRGB(0x00000F))));
        assertSurvives(Item.of(Material.ENCHANTED_BOOK).meta(EnchantmentStorageMeta.class, meta ->
                meta.addStoredEnchant(Enchantment.DAMAGE_ALL, 5, true)));
        assertSurvives(Item.of(Material.BANNER).meta(BannerMeta.class, meta -> {
            meta.setBaseColor(DyeColor.RED);
            meta.setPatterns(Arrays.asList(new Pattern(DyeColor.WHITE, PatternType.CROSS),
                    new Pattern(DyeColor.BLACK, PatternType.BORDER)));
        }));
        assertSurvives(Item.of(Material.WRITTEN_BOOK).meta(BookMeta.class, meta -> {
            meta.setTitle("Title");
            meta.setAuthor("Author");
            meta.setPages(Arrays.asList("One", "Two\nlines"));
        }));
        assertSurvives(Item.of(Material.FIREWORK).meta(FireworkMeta.class, meta -> {
            meta.setPower(3);
            meta.addEffects(EFFECT);
        }));
        assertSurvives(Item.of(Material.FIREWORK_CHARGE).meta(FireworkEffectMeta.class, meta -> meta.setEffect(EFFECT)));
    }

    @Test
    public void ampersandsThatAreNotColourCodesSurvive() {
        assertSurvives(Item.of(Material.STONE).meta(ItemMeta.class, meta -> {
            meta.setDisplayName("Fish &chips");
            meta.setLore(Collections.singletonList("§6Gold &and silver"));
        }));
        assertSurvives(Item.of(Material.BOOK_AND_QUILL).meta(BookMeta.class, meta -> meta.setPages(Collections.singletonList("a &b c"))));
    }

    @Test
    public void headsKeepTheirTexture() {
        String texture = Skull.url("http://textures.minecraft.net/texture/abc123").texture().orElseThrow(AssertionError::new);
        YamlConfiguration saved = save(toolkit.items().render(Item.head(Skull.texture(texture))));

        assertEquals(texture, saved.getString("skull"));
        assertEquals(texture, codec.read(saved).skull().flatMap(Skull::texture).orElse(null));
    }

    @Test
    public void writingReplacesWhatWasThere() {
        YamlConfiguration section = save(toolkit.items().render(Item.of(Material.STONE, "&aNamed")));

        codec.write(new ItemStack(Material.DIRT), section);

        assertEquals(Collections.singleton("material"), section.getKeys(false));
    }

    @Test
    public void handWrittenItemsMayUseColourCodes() {
        YamlConfiguration section = new YamlConfiguration();
        section.set("material", "STONE");
        section.set("name", "&aGreen");

        assertEquals("§aGreen", toolkit.items().render(codec.read(section)).getItemMeta().getDisplayName());
    }

    @Test
    public void unknownKeysAreRejected() {
        YamlConfiguration section = new YamlConfiguration();
        section.set("material", "STONE");
        section.set("colour", "RED");
        try {
            codec.read(section);
            fail("colour was accepted");
        } catch (MenuConfigException e) {
            assertEquals("item: colour: unknown key", e.getMessage());
        }
    }

    @Test
    public void aSkullOnAnotherMaterialIsReportedWithItsPath() {
        YamlConfiguration section = new YamlConfiguration();
        section.set("material", "STONE");
        section.set("skull", "Notch");
        try {
            codec.read(section);
            fail("a skull on stone was accepted");
        } catch (MenuConfigException e) {
            assertEquals("item: skull: Only SKULL_ITEM can have a skull, not STONE", e.getMessage());
        }
    }

    private void assertSurvives(Item item) {
        ItemStack stack = toolkit.items().render(item);
        assertEquals(stack, toolkit.items().render(codec.read(save(stack))));
    }

    private YamlConfiguration save(ItemStack stack) {
        YamlConfiguration written = new YamlConfiguration();
        codec.write(stack, written);
        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.loadFromString(written.saveToString());
        } catch (InvalidConfigurationException e) {
            throw new AssertionError(e);
        }
        return loaded;
    }
}
