package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.WindowProperty;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.junit.Test;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class WindowTypeTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void aNamedSlotPlacesAtItsOwnWindowCell() {
        Menu menu = Menu.of(WindowType.FURNACE, "Furnace", view ->
                view.place(WindowSlot.FURNACE_RESULT, Button.of(Item.of(Material.DIAMOND))));

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(2));
    }

    @Test
    public void placingANamedSlotOnTheWrongWindowTypeFails() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Chest", layout -> { }));

        expectFailure(IllegalArgumentException.class, () -> {
            view.place(WindowSlot.FURNACE_INGREDIENT, Button.of(Item.of(Material.DIAMOND)));
        });
    }

    @Test
    public void propertyWritesTheGivenValueToTheWindow() {
        Menu menu = Menu.of(WindowType.FURNACE, "Furnace", view -> view.property(WindowProperty.FURNACE_COOK_TIME, 42));

        toolkit.open(player, menu);

        assertEquals(Integer.valueOf(42), player.window().property(WindowProperty.FURNACE_COOK_TIME.id()));
    }

    @Test
    public void propertyOnTheWrongWindowTypeFails() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Chest", layout -> { }));

        expectFailure(IllegalArgumentException.class, () -> view.property(WindowProperty.FURNACE_COOK_TIME, 1));
    }

    @Test
    public void propertyFollowsAStateAndUpdatesWhenItChanges() {
        MutableState<Integer> cookTime = State.of(5);
        Menu menu = Menu.of(WindowType.FURNACE, "Furnace", view -> view.property(WindowProperty.FURNACE_COOK_TIME, cookTime));

        toolkit.open(player, menu);
        assertEquals(Integer.valueOf(5), player.window().property(WindowProperty.FURNACE_COOK_TIME.id()));

        cookTime.set(17);
        toolkit.scheduler().settle();

        assertEquals(Integer.valueOf(17), player.window().property(WindowProperty.FURNACE_COOK_TIME.id()));
    }

    @Test
    public void workbenchHasHolesThatCannotBePlacedInto() {
        MenuView view = toolkit.open(player, Menu.of(WindowType.WORKBENCH, "Workbench", layout -> { }));

        expectFailure(IndexOutOfBoundsException.class, () -> view.place(3, Button.of(Item.of(Material.DIAMOND))));
    }

    @Test
    public void aWorkbenchColumnThatStartsWithAHoleIsStillFilled() {
        toolkit.open(player, Menu.of(WindowType.WORKBENCH, "Workbench", view -> view.column(3, Item.of(Material.DIAMOND))));

        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void aRowOrColumnOutsideTheWindowFails() {
        MenuView view = toolkit.open(player, Menu.of(WindowType.WORKBENCH, "Workbench", layout -> { }));

        assertEquals("This 4x3 pane has no row 3",
                expectFailure(IndexOutOfBoundsException.class, () -> view.row(3, Item.of(Material.DIAMOND))).getMessage());
        assertEquals("This 4x3 pane has no column -1",
                expectFailure(IndexOutOfBoundsException.class, () -> view.column(-1, Item.of(Material.DIAMOND))).getMessage());
    }

    @Test
    public void workbenchResultIsANamedSlotMappedToItsOwnWindowSlot() {
        Menu menu = Menu.of(WindowType.WORKBENCH, "Workbench", view ->
                view.place(WindowSlot.WORKBENCH_RESULT, Button.of(Item.of(Material.DIAMOND))));

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void aChestHasOneToSixRowsOfNine() {
        for (int rows = 1; rows <= 6; rows++) {
            toolkit.open(player, Menu.chest(rows, "Chest", view -> { }));
            assertEquals(rows * 9, player.window().spec().size());
        }
        for (int rows : new int[]{0, 7}) {
            assertEquals("A chest needs between 1 and 6 rows, got " + rows,
                    expectFailure(IllegalArgumentException.class, () -> Menu.chest(rows, "Chest", view -> { })).getMessage());
        }
    }

    @Test
    public void theBrewingTimeIsWrittenAsPropertyZero() {
        toolkit.open(player, Menu.of(WindowType.BREWING_STAND, "Brewing", view -> view.property(WindowProperty.BREWING_TIME, 400)));

        assertEquals(Integer.valueOf(400), player.window().property(0));
    }

    @Test
    public void aClickTheServerSawNothingInIsCorrected() {
        toolkit.open(player, Menu.chest(1, "Chest", layout -> { }));

        toolkit.menus().events().click(player.handle(), 0, ClickType.LEFT, InventoryAction.NOTHING, -1);
        assertEquals(0, player.window().resends());
        toolkit.scheduler().settle();

        assertEquals(1, player.window().resends());
    }

    @Test
    public void onlyWindowsWithAResultOfTheClientAreSentAgainAfterOtherClicks() {
        assertEquals(0, resendsAfterAClick(WindowType.CHEST));
        assertEquals(0, resendsAfterAClick(WindowType.FURNACE));
        assertEquals(1, resendsAfterAClick(WindowType.WORKBENCH));
        assertEquals(1, resendsAfterAClick(WindowType.ANVIL));
        assertEquals(1, resendsAfterAClick(WindowType.MERCHANT));
    }

    private int resendsAfterAClick(WindowType type) {
        toolkit.open(player, Menu.of(type, "Window", layout -> layout.place(0, Button.of(Item.of(Material.STONE)))));
        toolkit.click(player, 0, ClickType.RIGHT);
        return player.window().resends();
    }
}
