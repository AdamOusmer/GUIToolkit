package com.itsmavey.guitoolkit.item;

import com.itsmavey.guitoolkit.testing.TestServer;
import org.bukkit.Material;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class ItemTest {

    @BeforeClass
    public static void installServer() {
        TestServer.install();
    }

    @Test
    public void eachChangeReturnsANewInstanceLeavingTheOriginalUnchanged() {
        Item original = Item.of(Material.STONE);
        Item named = original.name("Named");

        assertFalse(original.name().isPresent());
        assertEquals("§fNamed", named.name().get());
    }

    @Test
    public void nameDefaultsToWhiteWhenNotAlreadyColored() {
        Item item = Item.of(Material.STONE).name("Plain");

        assertEquals("\u00A7fPlain", item.name().get());
    }

    @Test
    public void nameKeepsAnExistingColorCodeUnchanged() {
        Item item = Item.of(Material.STONE).name("&aGreen");

        assertEquals("\u00A7aGreen", item.name().get());
    }

    @Test
    public void loreDefaultsToDarkPurpleWhenNotAlreadyColored() {
        Item item = Item.of(Material.STONE).lore("Plain line");

        assertEquals(Collections.singletonList("\u00A75Plain line"), item.lore());
    }

    @Test
    public void addLoreAppendsToTheExistingLines() {
        Item item = Item.of(Material.STONE).lore("first").addLore("second");

        assertEquals(Arrays.asList("\u00A75first", "\u00A75second"), item.lore());
    }

    @Test
    public void hasLoreDiffersFromAnEmptyLoreList() {
        Item withoutLore = Item.of(Material.STONE);
        Item withEmptyLore = Item.of(Material.STONE).lore(Collections.<String>emptyList());

        assertFalse(withoutLore.hasLore());
        assertTrue(withEmptyLore.hasLore());
        assertTrue(withoutLore.lore().isEmpty());
        assertTrue(withEmptyLore.lore().isEmpty());
    }

    @Test
    public void amountMustBeBetweenOneAndSixtyFour() {
        Item item = Item.of(Material.STONE);

        expectFailure(IllegalArgumentException.class, () -> item.amount(0));

        expectFailure(IllegalArgumentException.class, () -> item.amount(65));

        assertEquals(64, item.amount(64).amount());
    }

    @Test
    public void baseReturnsADefensiveCopyEveryTime() {
        Item item = Item.of(Material.STONE);

        assertNotSame(item.base(), item.base());
    }

    @Test
    public void tagRejectsAnUnsupportedValueType() {
        Item item = Item.of(Material.STONE);

        expectFailure(IllegalArgumentException.class, () -> item.tag("key", new Object()));
    }

    @Test
    public void tagAcceptsStringsNumbersBooleansAndLists() {
        Item item = Item.of(Material.STONE)
                .tag("a", "text")
                .tag("b", 5)
                .tag("c", true)
                .tag("d", Arrays.asList("x", "y"));

        assertEquals("text", item.tags().get("a"));
        assertEquals(5, item.tags().get("b"));
        assertEquals(true, item.tags().get("c"));
        assertEquals(Arrays.asList("x", "y"), item.tags().get("d"));
    }

    @Test
    public void tagRejectsAListWithAnythingButTexts() {
        Item item = Item.of(Material.STONE);

        assertEquals("Tag lines can only hold a list of texts, got 5",
                expectFailure(IllegalArgumentException.class, () -> item.tag("lines", Arrays.asList("x", 5))).getMessage());
    }

    @Test
    public void aListChangedAfterwardsLeavesTheTagAlone() {
        List<String> lines = new ArrayList<>(Arrays.asList("x"));
        Item item = Item.of(Material.STONE).tag("lines", lines);

        lines.add("y");

        assertEquals(Collections.singletonList("x"), item.tags().get("lines"));
    }

    @Test
    public void parseReadsAMaterialWithOptionalData() {
        assertEquals(Material.STONE, Item.parse("STONE").get().material());
        assertEquals(Material.STONE, Item.parse("STONE:3").get().material());
        assertEquals(3, Item.parse("STONE:3").get().base().getDurability());
    }

    @Test
    public void parseReturnsEmptyForAnUnknownMaterialOrFormat() {
        assertFalse(Item.parse("NOT_A_MATERIAL").isPresent());
        assertFalse(Item.parse("STONE:notanumber").isPresent());
        assertFalse(Item.parse(null).isPresent());
    }

    @Test
    public void skullRequiresASkullItem() {
        Item item = Item.of(Material.STONE);

        expectFailure(IllegalArgumentException.class, () -> item.skull(Skull.player("Steve")));
    }

    @Test
    public void headBuildsASkullItemWithTheGivenSkull() {
        Skull skull = Skull.player("Steve");
        Item head = Item.head(skull, "Steve's head");

        assertEquals(Material.SKULL_ITEM, head.material());
        assertEquals(skull, head.skull().get());
    }

    @Test
    public void glowAndUnbreakableAreIndependentFlags() {
        Item item = Item.of(Material.STONE);

        assertFalse(item.glowing());
        assertFalse(item.unbreakable());

        assertTrue(item.glow(true).glowing());
        assertFalse(item.glow(true).unbreakable());
        assertTrue(item.unbreakable(true).unbreakable());
        assertFalse(item.unbreakable(true).glowing());
    }

    @Test
    public void metaEditFailsWhenTheMaterialHasNoSuchMeta() {
        Item item = Item.of(Material.STONE).meta(BannerMeta.class, meta -> { });
        ItemMeta meta = Item.of(Material.STONE).base().getItemMeta();

        expectFailure(IllegalArgumentException.class, () -> item.editMeta(meta));
    }

    @Test
    public void metaEditAppliesWhenTheTypeMatches() {
        Item item = Item.of(Material.STONE).meta(ItemMeta.class, meta -> meta.setDisplayName("Edited"));
        ItemMeta meta = Item.of(Material.STONE).base().getItemMeta();

        item.editMeta(meta);

        assertEquals("Edited", meta.getDisplayName());
    }
}
