package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FlowTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");
    private final Item a = Item.of(Material.STONE, "A");
    private final Item b = Item.of(Material.STONE, "B");
    private final Item c = Item.of(Material.STONE, "C");
    private final Item d = Item.of(Material.STONE, "D");

    @Test
    public void horizontalFlowPlacesItemsLeftToRight() {
        Menu menu = Menu.chest(1, "Flow", view -> view.flow(Direction.HORIZONTAL).items(a, b, c));

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals("§fB", player.window().name(1));
        assertEquals("§fC", player.window().name(2));
        for (int slot = 3; slot < 9; slot++) {
            assertEquals(Material.AIR, player.window().material(slot));
        }
    }

    @Test
    public void gapLeavesCellsEmptyBetweenItems() {
        Menu menu = Menu.chest(1, "Flow", view -> view.flow(Direction.HORIZONTAL).gap(1).items(a, b, c));

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals(Material.AIR, player.window().material(1));
        assertEquals("§fB", player.window().name(2));
        assertEquals(Material.AIR, player.window().material(3));
        assertEquals("§fC", player.window().name(4));
    }

    @Test
    public void centeredCentersEachLineInsteadOfStartingAtItsBeginning() {
        Menu menu = Menu.chest(1, "Flow", view -> view.flow(Direction.HORIZONTAL).centered().items(a, b));

        toolkit.open(player, menu);

        assertEquals(Material.AIR, player.window().material(0));
        assertEquals(Material.AIR, player.window().material(1));
        assertEquals(Material.AIR, player.window().material(2));
        assertEquals("§fA", player.window().name(3));
        assertEquals("§fB", player.window().name(4));
        assertEquals(Material.AIR, player.window().material(5));
    }

    @Test
    public void repeatedFillsEveryCellStartingOverWithTheFirstItem() {
        Menu menu = Menu.chest(1, "Flow", view -> {
            Pane row = view.pane(0, 0, 4, 1);
            row.flow(Direction.HORIZONTAL).repeated().items(a, b);
        });

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals("§fB", player.window().name(1));
        assertEquals("§fA", player.window().name(2));
        assertEquals("§fB", player.window().name(3));
    }

    @Test
    public void onlyRestrictsPlacementToCellsMarkedByALayoutKey() {
        Menu menu = Menu.chest(1, "Flow", view -> {
            view.layout("fff      ");
            view.flow(Direction.HORIZONTAL).only('f').items(a, b, c);
        });

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals("§fB", player.window().name(1));
        assertEquals("§fC", player.window().name(2));
        for (int slot = 3; slot < 9; slot++) {
            assertEquals(Material.AIR, player.window().material(slot));
        }
    }

    @Test
    public void tooManyItemsForTheAvailableCellsFails() {
        Menu menu = Menu.chest(1, "Flow", view -> {
            Pane row = view.pane(0, 0, 2, 1);
            row.flow(Direction.HORIZONTAL).items(a, b, c);
        });

        toolkit.open(player, menu);

        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void verticalFlowPlacesItemsTopToBottomThenWrapsToTheNextColumn() {
        Menu menu = Menu.chest(2, "Flow", view -> {
            Pane square = view.pane(0, 0, 2, 2);
            square.flow(Direction.VERTICAL).items(a, b, c);
        });

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals("§fB", player.window().name(9));
        assertEquals("§fC", player.window().name(1));
        assertEquals(Material.AIR, player.window().material(10));
    }
}
