package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

public class StorageOnTheServerTest extends ServerTest {

    private static final int HOTBAR = 9 + 27;
    private static final int OUTSIDE = -999;

    private final Storage storage = Storage.of(9);

    @Test
    public void itemsCanBePlacedAndTakenAgain() {
        give(0, 10);
        openStorage();

        click(HOTBAR, LEFT, ClickMode.CLICK);
        assertEquals(10, alex.bukkit().getItemOnCursor().getAmount());
        click(0, RIGHT, ClickMode.CLICK);
        assertEquals(1, storage.get(0).getAmount());
        assertEquals(9, client.cursor().getAmount());
        click(1, LEFT, ClickMode.CLICK);
        assertEquals(9, storage.get(1).getAmount());
        assertNull(client.cursor());

        click(0, LEFT, ClickMode.CLICK);
        assertNull(storage.get(0));
        assertEquals(1, client.cursor().getAmount());
        assertTotal(10);
    }

    @Test
    public void shiftClicksMoveBothWays() {
        give(0, 64);
        openStorage();

        click(HOTBAR, LEFT, ClickMode.SHIFT);
        assertEquals(64, storage.get(0).getAmount());
        assertNull(client.slot(HOTBAR));

        click(0, LEFT, ClickMode.SHIFT);
        assertNull(storage.get(0));
        assertNull(client.slot(0));
        assertTotal(64);
    }

    @Test
    public void draggingSpreadsTheCursor() {
        give(0, 10);
        openStorage();
        click(HOTBAR, LEFT, ClickMode.CLICK);

        client.click(OUTSIDE, 0, ClickMode.DRAG.ordinal());
        client.click(0, 1, ClickMode.DRAG.ordinal());
        client.click(1, 1, ClickMode.DRAG.ordinal());
        client.click(2, 1, ClickMode.DRAG.ordinal());
        client.click(OUTSIDE, 2, ClickMode.DRAG.ordinal());
        server.ticks(2);

        assertEquals(3, storage.get(0).getAmount());
        assertEquals(3, storage.get(1).getAmount());
        assertEquals(3, storage.get(2).getAmount());
        assertEquals(1, client.cursor().getAmount());
        assertTotal(10);
    }

    @Test
    public void numberKeysSwapWithTheHotbar() {
        give(3, 5);
        openStorage();

        click(4, 3, ClickMode.NUMBER_KEY);
        assertEquals(5, storage.get(4).getAmount());
        assertNull(client.slot(HOTBAR + 3));

        click(4, 8, ClickMode.NUMBER_KEY);
        assertNull(storage.get(4));
        assertEquals(5, client.slot(HOTBAR + 8).getAmount());
        assertTotal(5);
    }

    @Test
    public void aDoubleClickCollectsFromEverywhere() {
        give(0, 10);
        storage.set(3, new ItemStack(Material.STONE, 20));
        storage.set(5, new ItemStack(Material.STONE, 7));
        openStorage();

        click(3, LEFT, ClickMode.CLICK);
        click(3, LEFT, ClickMode.DOUBLE);

        assertEquals(37, client.cursor().getAmount());
        assertNull(client.slot(5));
        assertNull(client.slot(HOTBAR));
        assertTotal(37);
    }

    @Test
    public void theCursorItemSurvivesOpeningAnotherMenu() {
        give(0, 10);
        openStorage();
        click(HOTBAR, LEFT, ClickMode.CLICK);

        open(Menu.chest(1, "Other", view -> view.storage(0, 0, 9, 1, storage)));

        assertEquals("\"Other\"", client.title());
        assertEquals(10, client.cursor().getAmount());
        assertTotal(10);
    }

    @Test
    public void buttonsNeverGiveTheirItem() {
        give(0, 10);
        open(Menu.chest(1, "Button", view -> view.button(0, 0, Item.of(Material.DIAMOND), player -> { })));

        click(0, LEFT, ClickMode.SHIFT);
        click(0, 2, ClickMode.NUMBER_KEY);
        click(0, 0, ClickMode.DROP);
        click(0, RIGHT, ClickMode.CLICK);
        click(HOTBAR, LEFT, ClickMode.CLICK);
        click(0, LEFT, ClickMode.CLICK);
        click(0, LEFT, ClickMode.DOUBLE);

        assertEquals(Material.DIAMOND, client.slot(0).getType());
        assertEquals(0, amount(Material.DIAMOND));
        assertTotal(10);
    }

    private void give(int slot, int amount) {
        alex.bukkit().getInventory().setItem(slot, new ItemStack(Material.STONE, amount));
    }

    private void openStorage() {
        open(Menu.chest(1, "Storage", view -> view.storage(0, 0, 9, 1, storage)));
    }

    private void assertTotal(int expected) {
        assertEquals(expected, amount(Material.STONE));
    }

    private int amount(Material material) {
        Stream<ItemStack> held = Stream.concat(
                Arrays.stream(alex.bukkit().getInventory().getContents()), Arrays.stream(storage.contents()));
        return Stream.concat(held, Stream.of(alex.bukkit().getItemOnCursor()))
                .filter(Objects::nonNull).filter(stack -> stack.getType() == material).mapToInt(ItemStack::getAmount).sum();
    }

    @Test
    public void anItemLeavesTheMenuWithoutAnyMark() {
        ItemStack sword = new ItemStack(Material.IRON_SWORD);
        Storage storage = Storage.of(sword);
        open(Menu.chest(1, "Loot", view -> view.storage(0, 0, 1, 1, storage)));

        click(0, LEFT, ClickMode.SHIFT);

        assertEquals(sword, alex.bukkit().getInventory().getItem(8));
        assertFalse(alex.bukkit().getInventory().getItem(8).hasItemMeta());
    }
}
