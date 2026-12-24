package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PaneTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void nestingPlacesAChildPaneInsideTheParentAtAnOffset() {
        Menu menu = Menu.chest(2, "Pane", view ->
                view.pane(2, 1, 3, 1, child -> child.item(0, 0, Item.of(Material.DIAMOND))));

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(11));
    }

    @Test
    public void aNewerSiblingOfEqualPriorityCoversAnOlderOne() {
        Menu menu = Menu.chest(1, "Pane", view -> {
            view.pane(0, 0, 1, 1).item(0, 0, Item.of(Material.COAL));
            view.pane(0, 0, 1, 1).item(0, 0, Item.of(Material.DIAMOND));
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void aHigherPriorityCoversALowerOneRegardlessOfCreationOrder() {
        Pane[] low = new Pane[1];
        Menu menu = Menu.chest(1, "Pane", view -> {
            low[0] = view.pane(0, 0, 1, 1);
            low[0].item(0, 0, Item.of(Material.COAL));
            view.pane(0, 0, 1, 1).item(0, 0, Item.of(Material.DIAMOND));
        });

        toolkit.open(player, menu);
        assertEquals(Material.DIAMOND, player.window().material(0));

        low[0].priority(5);
        toolkit.scheduler().settle();

        assertEquals(Material.COAL, player.window().material(0));
    }

    @Test
    public void hidingTheCoveringPaneRevealsWhatWasUnderneath() {
        Pane[] covering = new Pane[1];
        Menu menu = Menu.chest(1, "Pane", view -> {
            view.pane(0, 0, 1, 1).item(0, 0, Item.of(Material.COAL));
            covering[0] = view.pane(0, 0, 1, 1);
            covering[0].item(0, 0, Item.of(Material.DIAMOND));
        });

        toolkit.open(player, menu);
        assertEquals(Material.DIAMOND, player.window().material(0));

        covering[0].visible(false);
        toolkit.scheduler().settle();
        assertFalse(covering[0].isVisible());
        assertEquals(Material.COAL, player.window().material(0));

        covering[0].visible(true);
        toolkit.scheduler().settle();
        assertTrue(covering[0].isVisible());
        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void aClickGoesToTheVisibleElementNotTheOneCoveredByIt() {
        int[] lowClicks = {0};
        int[] highClicks = {0};
        Pane[] high = new Pane[1];
        Menu menu = Menu.chest(1, "Pane", view -> {
            view.pane(0, 0, 1, 1).button(0, 0, Item.of(Material.COAL), player -> lowClicks[0]++);
            high[0] = view.pane(0, 0, 1, 1);
            high[0].button(0, 0, Item.of(Material.DIAMOND), player -> highClicks[0]++);
        });

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(0, lowClicks[0]);
        assertEquals(1, highClicks[0]);

        high[0].visible(false);
        toolkit.scheduler().settle();
        toolkit.click(player, 0);

        assertEquals(1, lowClicks[0]);
        assertEquals(1, highClicks[0]);
    }

    @Test
    public void rotatingASquarePaneMovesItsElementsToTheNewCells() {
        int[] clicks = {0};
        Menu menu = Menu.chest(3, "Pane", view -> {
            Pane square = view.pane(0, 0, 3, 3);
            square.button(0, 0, Item.of(Material.DIAMOND), player -> clicks[0]++);
            square.rotate(90);
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(2));
        assertEquals(Material.AIR, player.window().material(0));

        toolkit.click(player, 2);
        assertEquals(1, clicks[0]);
    }

    @Test
    public void rotatingByANonMultipleOfNinetyDegreesFails() {
        Menu menu = Menu.chest(3, "Pane", view -> { });
        toolkit.open(player, menu);

        expectFailure(IllegalArgumentException.class, () -> {
            MenuView view = toolkit.view(player);
            Pane square = view.pane(0, 0, 3, 3);
            square.rotate(45);
        });
    }

    @Test
    public void flippingHorizontallySwapsLeftAndRight() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Pane", view -> {
            Pane row = view.pane(0, 0, 3, 1);
            row.button(0, 0, Item.of(Material.DIAMOND), player -> clicks[0]++);
            row.flip(Direction.HORIZONTAL);
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(2));
        assertEquals(Material.AIR, player.window().material(0));

        toolkit.click(player, 2);
        assertEquals(1, clicks[0]);
    }

    @Test
    public void packPlacesAtTheFirstFreeCellAndFailsWhenThereIsNoRoom() {
        Pane[] packed = new Pane[1];
        Menu menu = Menu.chest(1, "Pane", view -> {
            view.item(0, 0, Item.of(Material.STONE));
            packed[0] = view.pack(1, 1);
            packed[0].item(0, 0, Item.of(Material.DIAMOND));
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(1));

        MenuView view = toolkit.view(player);
        view.fill(Item.of(Material.COBBLESTONE));
        toolkit.scheduler().settle();

        expectFailure(IllegalStateException.class, () -> view.pack(1, 1));
    }

    @Test
    public void backgroundFillsEveryEmptyCellButLeavesExplicitElementsAlone() {
        Menu menu = Menu.chest(1, "Pane", view -> {
            view.item(0, 0, Item.of(Material.DIAMOND));
            view.background(Item.of(Material.STAINED_GLASS_PANE));
        });

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(0));
        for (int slot = 1; slot < 9; slot++) {
            assertEquals(Material.STAINED_GLASS_PANE, player.window().material(slot));
        }

        MenuView view = toolkit.view(player);
        view.background(null);
        toolkit.scheduler().settle();

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.AIR, player.window().material(1));
    }

    @Test
    public void theSameComponentRendersIdenticallyAsAMenuAndAsANestedPane() {
        Component twoButtons = new Component() {

            @Override
            public int width() {
                return 2;
            }

            @Override
            public int height() {
                return 1;
            }

            @Override
            public void build(Pane pane) {
                pane.item(0, 0, Item.of(Material.EMERALD));
                pane.item(1, 0, Item.of(Material.GOLD_INGOT));
            }
        };
        Menu menu = Menu.chest(1, "Pane", view -> {
            twoButtons.build(view);
            view.place(4, 0, twoButtons);
        });

        toolkit.open(player, menu);

        assertEquals(Material.EMERALD, player.window().material(0));
        assertEquals(Material.GOLD_INGOT, player.window().material(1));
        assertEquals(Material.EMERALD, player.window().material(4));
        assertEquals(Material.GOLD_INGOT, player.window().material(5));
    }

    @Test
    public void packLeavesOutAPaneThatFitsNowhere() {
        List<Boolean> packed = new ArrayList<>();
        toolkit.open(player, Menu.chest(1, "Pane", view -> {
            packed.add(view.pack(8, 1, pane -> pane.fill(Item.of(Material.STONE))));
            packed.add(view.pack(2, 1, pane -> pane.fill(Item.of(Material.DIRT))));
            packed.add(view.pack(1, 1, pane -> pane.fill(Item.of(Material.GLASS))));
        }));

        assertEquals(Arrays.asList(true, false, true), packed);
        assertEquals(Material.STONE, player.window().material(7));
        assertEquals(Material.GLASS, player.window().material(8));
    }

    @Test
    public void aSecondItemInTheSameCellReplacesTheFirst() {
        toolkit.open(player, Menu.chest(2, "Pane", view -> {
            view.item(1, 1, Item.of(Material.STONE));
            view.place(10, Button.of(Item.of(Material.DIRT)));
        }));

        assertEquals(Material.DIRT, player.window().material(10));
    }

    @Test
    public void decorationsFillOnlyWhatIsStillFree() {
        toolkit.open(player, Menu.chest(4, "Pane", view -> {
            view.item(0, 0, Item.of(Material.DIAMOND));
            view.border(Item.of(Material.GLASS), Item.of(Material.STONE));
            view.row(1, Item.of(Material.DIRT));
            view.column(4, Item.of(Material.COAL));
            view.fill(Item.of(Material.PAPER));
        }));

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.GLASS, player.window().material(1));
        assertEquals(Material.STONE, player.window().material(2));
        assertEquals(Material.DIRT, player.window().material(10));
        assertEquals(Material.DIRT, player.window().material(13));
        assertEquals(Material.COAL, player.window().material(22));
        assertEquals(Material.PAPER, player.window().material(19));
    }

    @Test
    public void aBorderOfOneRowIsTheWholeRow() {
        toolkit.open(player, Menu.chest(1, "Pane", view -> view.border(Item.of(Material.GLASS))));

        assertEquals(Material.GLASS, player.window().material(4));
    }

    @Test
    public void packCanGoDownTheColumnsFirst() {
        toolkit.open(player, Menu.chest(2, "Pane", view -> {
            view.pack(Direction.VERTICAL, 1, 1, pane -> pane.fill(Item.of(Material.STONE)));
            view.pack(Direction.VERTICAL, 1, 1, pane -> pane.fill(Item.of(Material.DIRT)));
            view.pack(Direction.VERTICAL, 10, 3, pane -> pane.fill(Item.of(Material.GLASS)));
        }));

        assertEquals(Material.STONE, player.window().material(0));
        assertEquals(Material.DIRT, player.window().material(9));
        assertEquals(Material.AIR, player.window().material(1));
    }
}
