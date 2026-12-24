package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class SlotIteratorTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void horizontalIterationVisitsCellsLeftToRightThenWraps() {
        Menu menu = Menu.chest(1, "SlotIterator", view -> {
            Pane row = view.pane(0, 0, 3, 1);
            SlotIterator iterator = row.iterator(Direction.HORIZONTAL);
            iterator.next().place(Button.of(Item.of(Material.STONE, "1")));
            iterator.next().place(Button.of(Item.of(Material.STONE, "2")));
            iterator.next().place(Button.of(Item.of(Material.STONE, "3")));
            assertEquals(0, iterator.overwrite(true).next().x());
        });

        toolkit.open(player, menu);

        assertEquals("§f1", player.window().name(0));
        assertEquals("§f2", player.window().name(1));
        assertEquals("§f3", player.window().name(2));
    }

    @Test
    public void verticalIterationVisitsCellsTopToBottomBeforeTheNextColumn() {
        Menu menu = Menu.chest(2, "SlotIterator", view -> {
            Pane square = view.pane(0, 0, 2, 2);
            SlotIterator iterator = square.iterator(Direction.VERTICAL);
            iterator.next().place(Button.of(Item.of(Material.STONE, "1")));
            iterator.next().place(Button.of(Item.of(Material.STONE, "2")));
            iterator.next().place(Button.of(Item.of(Material.STONE, "3")));
        });

        toolkit.open(player, menu);

        assertEquals("§f1", player.window().name(0));
        assertEquals("§f2", player.window().name(9));
        assertEquals("§f3", player.window().name(1));
    }

    @Test
    public void previousMovesBackwardStartingFromTheLastCellAndWraps() {
        Menu menu = Menu.chest(1, "SlotIterator", view -> {
            Pane row = view.pane(0, 0, 3, 1);
            SlotIterator iterator = row.iterator(Direction.HORIZONTAL);
            iterator.previous().place(Button.of(Item.of(Material.STONE, "last")));
            iterator.previous().place(Button.of(Item.of(Material.STONE, "middle")));
        });

        toolkit.open(player, menu);

        assertEquals("§flast", player.window().name(2));
        assertEquals("§fmiddle", player.window().name(1));
        assertEquals(Material.AIR, player.window().material(0));
    }

    @Test
    public void skipExcludesACellFromIteration() {
        Menu menu = Menu.chest(1, "SlotIterator", view -> {
            Pane row = view.pane(0, 0, 3, 1);
            SlotIterator iterator = row.iterator(Direction.HORIZONTAL).skip(1, 0);
            iterator.next().place(Button.of(Item.of(Material.STONE, "first")));
            iterator.next().place(Button.of(Item.of(Material.STONE, "second")));

            expectFailure(IllegalStateException.class, () -> iterator.next());
        });

        toolkit.open(player, menu);

        assertEquals("§ffirst", player.window().name(0));
        assertEquals(Material.AIR, player.window().material(1));
        assertEquals("§fsecond", player.window().name(2));
    }

    @Test
    public void byDefaultOccupiedCellsAreSkipped() {
        Menu menu = Menu.chest(1, "SlotIterator", view -> {
            Pane row = view.pane(0, 0, 2, 1);
            row.item(0, 0, Item.of(Material.DIRT));
            row.iterator(Direction.HORIZONTAL).next().place(Button.of(Item.of(Material.STONE, "here")));
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIRT, player.window().material(0));
        assertEquals("§fhere", player.window().name(1));
    }

    @Test
    public void overwriteAllowsRevisitingAnOccupiedCell() {
        Menu menu = Menu.chest(1, "SlotIterator", view -> {
            Pane row = view.pane(0, 0, 2, 1);
            row.item(0, 0, Item.of(Material.DIRT));
            row.iterator(Direction.HORIZONTAL).overwrite(true).next().place(Button.of(Item.of(Material.STONE, "here")));
        });

        toolkit.open(player, menu);

        assertEquals("§fhere", player.window().name(0));
    }

    @Test
    public void askingForThePositionBeforeMovingFails() {
        MenuView view = toolkit.open(player, Menu.chest(1, "SlotIterator", layout -> { }));

        expectFailure(IllegalStateException.class, () -> view.iterator(Direction.HORIZONTAL).x());
    }
}
