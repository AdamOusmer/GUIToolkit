package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Window;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class NavigationTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void goingBackKeepsTheSameViewAndItsState() {
        MutableState<Integer> counter = State.of(0);
        Menu child = Menu.chest(1, "Child", view -> view.back(0, 0));
        Menu parent = Menu.chest(1, "Parent", view -> {
            view.counter(0, 0, Item.of(Material.STONE), counter);
            view.button(1, 0, Item.of(Material.IRON_INGOT), p -> view.open(child));
        });

        MenuView parentView = toolkit.open(player, parent);
        toolkit.click(player, 0);
        assertEquals(1, counter.get().intValue());

        toolkit.click(player, 1);
        assertEquals("Child", player.window().title());

        toolkit.click(player, 0);
        assertSame(parentView, toolkit.view(player));
        assertEquals(1, counter.get().intValue());
    }

    @Test
    public void backGoesThroughSeveralMenusOneStepAtATime() {
        Menu grandchild = Menu.chest(1, "Grandchild", view -> view.back(0, 0));
        Menu child = Menu.chest(1, "Child", view -> {
            view.back(0, 0);
            view.button(1, 0, Item.of(Material.STONE), p -> view.open(grandchild));
        });
        Menu parent = Menu.chest(1, "Parent", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.open(child)));

        toolkit.open(player, parent);
        toolkit.click(player, 0);
        toolkit.click(player, 1);
        assertEquals("Grandchild", player.window().title());

        toolkit.click(player, 0);
        assertEquals("Child", player.window().title());

        toolkit.click(player, 0);
        assertEquals("Parent", player.window().title());
        assertFalse(toolkit.view(player).canBack());
    }

    @Test
    public void replaceWithSkipsTheMenuItReplaces() {
        List<String> events = new ArrayList<>();
        Menu grandchild = Menu.chest(1, "Grandchild", view -> view.back(0, 0));
        Menu child = Menu.chest(1, "Child", view -> {
            view.onClose(p -> events.add("child closed"));
            view.button(0, 0, Item.of(Material.STONE), p -> view.replaceWith(grandchild));
        });
        Menu parent = Menu.chest(1, "Parent", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.open(child)));

        MenuView parentView = toolkit.open(player, parent);
        toolkit.click(player, 0);
        toolkit.click(player, 0);

        assertEquals("Grandchild", player.window().title());
        assertEquals(Arrays.asList("child closed"), events);

        toolkit.click(player, 0);
        assertSame(parentView, toolkit.view(player));
    }

    @Test
    public void definitionParentIsUsedWhenThereIsNoPreviousMenu() {
        Menu parent = Menu.chest(1, "Parent", view -> { });
        Menu child = Menu.chest(1, "Child", view -> { }).parent(parent);

        MenuView view = toolkit.open(player, child);
        assertTrue(view.canBack());

        view.back();
        toolkit.scheduler().settle();

        assertEquals("Parent", player.window().title());
        assertFalse(toolkit.view(player).canBack());
    }

    @Test
    public void theLastOfSeveralOpenRequestsInOneTickWins() {
        List<String> opened = new ArrayList<>();
        Menu menuB = Menu.chest(1, "B", view -> opened.add("B"));
        Menu menuC = Menu.chest(1, "C", view -> opened.add("C"));
        Menu menuD = Menu.chest(1, "D", view -> opened.add("D"));
        Menu menuA = Menu.chest(1, "A", view -> view.button(0, 0, Item.of(Material.STONE), p -> {
            view.open(menuB);
            view.open(menuC);
            view.open(menuD);
        }));

        toolkit.open(player, menuA);
        toolkit.click(player, 0);

        assertEquals("D", player.window().title());
        assertEquals(Arrays.asList("D"), opened);
    }

    @Test
    public void cancellingFromTheLayoutShowsNothingWhenNoneWasOpenBefore() {
        Menu cancelled = Menu.chest(1, "Nope", MenuView::cancel);

        toolkit.open(player, cancelled);

        assertNull(toolkit.view(player));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void cancellingFromTheLayoutLeavesAnAlreadyOpenMenuUntouched() {
        Menu shop = Menu.chest(1, "Shop", view -> { });
        MenuView view = toolkit.open(player, shop);
        Menu cancelled = Menu.chest(1, "Nope", MenuView::cancel);

        toolkit.open(player, cancelled);

        assertSame(view, toolkit.view(player));
        assertTrue(view.window().isOpen());
    }

    @Test
    public void cancellingFromOnlyForShowsNothingWhenNoneWasOpenBefore() {
        Menu restricted = Menu.chest(1, "VIP", view -> { }).onlyFor(p -> false);

        toolkit.open(player, restricted);

        assertNull(toolkit.view(player));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void cancellingFromOnlyForLeavesAnAlreadyOpenMenuUntouched() {
        Menu shop = Menu.chest(1, "Shop", view -> { });
        MenuView view = toolkit.open(player, shop);
        Menu restricted = Menu.chest(1, "VIP", v -> { }).onlyFor(p -> false);

        toolkit.open(player, restricted);

        assertSame(view, toolkit.view(player));
        assertTrue(view.window().isOpen());
    }

    @Test
    public void openingCancelledByARefusedWindowShowsNothingWhenNoneWasOpenBefore() {
        toolkit.refuseNextWindow();
        Menu menu = Menu.chest(1, "Shop", view -> { });

        toolkit.open(player, menu);

        assertNull(toolkit.view(player));
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void openingCancelledByARefusedWindowAlsoClosesTheMenuThatWasOpenBefore() {
        List<String> events = new ArrayList<>();
        Menu shop = Menu.chest(1, "Shop", view -> view.onClose(p -> events.add("shop closed")));
        toolkit.open(player, shop);

        toolkit.refuseNextWindow();
        Menu other = Menu.chest(2, "Other", view -> { });
        toolkit.open(player, other);

        assertNull(toolkit.view(player));
        assertEquals(Arrays.asList("shop closed"), events);
    }

    @Test
    public void aLayoutThatThrowsIsLoggedAndOpensNothingWhenNoneWasOpenBefore() {
        Menu broken = Menu.chest(1, "Broken", view -> {
            throw new IllegalStateException("boom");
        });

        toolkit.open(player, broken);

        assertNull(toolkit.view(player));
        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void aLayoutThatThrowsIsLoggedAndLeavesAnAlreadyOpenMenuUntouched() {
        Menu shop = Menu.chest(1, "Shop", view -> { });
        MenuView view = toolkit.open(player, shop);
        Menu broken = Menu.chest(1, "Broken", v -> {
            throw new IllegalStateException("boom");
        });

        toolkit.open(player, broken);

        assertSame(view, toolkit.view(player));
        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void aFollowedStateThatFailsDoesNotKeepTheMenuFromOpening() {
        MutableState<Integer> buyers = State.of(0);
        State<Integer> share = buyers.map(count -> 10 / count);
        List<Integer> seen = new ArrayList<>();
        toolkit.open(player, Menu.chest(1, "Shop", view -> { }));

        toolkit.open(player, Menu.chest(1, "Shares", view -> view.follow(share, seen::add)));

        assertEquals("Shares", player.window().title());
        assertEquals(1, toolkit.problems().size());

        buyers.set(5);
        toolkit.scheduler().settle();
        assertEquals(Arrays.asList(2), seen);
    }

    @Test
    public void aMenuThatCannotBeDrawnAlsoClosesTheMenuThatWasOpenBefore() {
        List<String> events = new ArrayList<>();
        WindowType broken = WindowType.custom("broken", 9, 1);
        toolkit.menus().register(broken, (viewer, spec, input) -> new BrokenWindow());
        toolkit.open(player, Menu.chest(1, "Shop", view -> view.onClose(p -> events.add("shop closed"))));

        toolkit.open(player, Menu.of(broken, "Vault", view -> view.item(0, 0, Item.of(Material.STONE))));

        assertNull(player.window());
        assertEquals(Arrays.asList("shop closed"), events);
    }

    @Test
    public void hooksRunOnceAndInOrder() {
        List<String> events = new ArrayList<>();
        Menu grandchild = Menu.chest(1, "Grandchild", view -> {
            view.onOpen(p -> events.add("grandchild opened"));
            view.onClose(p -> events.add("grandchild closed"));
            view.back(0, 0);
        });
        Menu child = Menu.chest(1, "Child", view -> {
            view.onOpen(p -> events.add("child opened"));
            view.onResume(from -> events.add("child resumed"));
            view.onClose(p -> events.add("child closed"));
            view.button(0, 0, Item.of(Material.STONE), p -> view.open(grandchild));
        });
        Menu parent = Menu.chest(1, "Parent", view -> {
            view.onOpen(p -> events.add("parent opened"));
            view.onClose(p -> events.add("parent closed"));
            view.button(0, 0, Item.of(Material.STONE), p -> view.open(child));
        });

        toolkit.open(player, parent);
        toolkit.click(player, 0);
        toolkit.click(player, 0);
        toolkit.click(player, 0);

        assertEquals(Arrays.asList("parent opened", "child opened", "grandchild opened", "grandchild closed", "child resumed"),
                events);

        toolkit.escape(player);

        assertEquals(Arrays.asList("parent opened", "child opened", "grandchild opened", "grandchild closed", "child resumed",
                "child closed", "parent closed"), events);
    }

    @Test
    public void cursorItemSurvivesAMenuChangeAndGoesToTheInventoryOnClosing() {
        player.cursor(new ItemStack(Material.DIAMOND, 3));
        Menu child = Menu.chest(1, "Child", view -> { });
        Menu parent = Menu.chest(1, "Parent", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.open(child)));

        toolkit.open(player, parent);
        toolkit.click(player, 0);

        assertEquals(Material.DIAMOND, player.cursor().getType());
        assertEquals(3, player.cursor().getAmount());

        toolkit.escape(player);

        assertNull(player.cursor());
        assertEquals(3, player.count(Material.DIAMOND));
    }

    @Test
    public void opensWhenRequestedFromAnotherThread() throws InterruptedException {
        Menu menu = Menu.chest(1, "Async", view -> { });

        Thread thread = new Thread(() -> toolkit.menus().open(player.handle(), menu));
        thread.start();
        thread.join();
        toolkit.scheduler().settle();

        assertEquals("Async", player.window().title());
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test(expected = IllegalStateException.class)
    public void duplicateWindowRegistrationFails() {
        toolkit.menus().register(WindowType.CHEST, (viewer, spec, input) -> null);
    }

    @Test
    public void aChangeOfRowsRunsTheLayoutAgainWithoutAnyHook() {
        List<String> events = new ArrayList<>();
        Menu menu = Menu.chest(1, "Bag", view -> {
            events.add("layout of " + view.height());
            view.onOpen(p -> events.add("opened"));
            view.onResume(p -> events.add("resumed"));
            view.onClose(p -> events.add("closed"));
        });
        MenuView small = toolkit.open(player, menu);

        small.rows(3);
        toolkit.scheduler().settle();

        assertEquals(27, player.window().spec().size());
        assertEquals(menu, toolkit.view(player).menu());
        assertFalse(small.isOpen());
        toolkit.escape(player);
        assertEquals(Arrays.asList("layout of 1", "opened", "layout of 3", "closed"), events);
    }

    @Test
    public void aChangeOfRowsKeepsTheWayBackAndTheCursor() {
        Menu bag = Menu.chest(1, "Bag", view -> { });
        MenuView shop = toolkit.open(player, Menu.chest(1, "Shop", view -> { }));
        shop.open(bag);
        toolkit.scheduler().settle();
        player.cursor(new ItemStack(Material.DIRT, 5));

        toolkit.view(player).rows(2);
        toolkit.scheduler().settle();
        assertEquals(5, player.cursor().getAmount());
        toolkit.view(player).back();
        toolkit.scheduler().settle();

        assertEquals(shop, toolkit.view(player));
    }

    @Test
    public void aLayoutThatFailsForTheNewRowsLeavesTheMenuOpen() {
        MenuView view = toolkit.open(player, Menu.chest(2, "Bag", layout -> layout.item(0, 1, Item.of(Material.STONE))));

        view.rows(1);
        toolkit.scheduler().settle();

        assertEquals(view, toolkit.view(player));
        assertEquals(1, toolkit.problems().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void aChestCannotHaveSevenRows() {
        toolkit.open(player, Menu.chest(1, "Bag", view -> { })).rows(7);
    }

    @Test
    public void dataForOneOpeningIsReadyForTheFirstDrawing() {
        toolkit.open(player, profileOf("Bob", 3));

        assertEquals("Bob", player.window().title());
        assertEquals("§f3", player.window().name(0));

        toolkit.click(player, 0);

        assertEquals("§f4", player.window().name(0));
    }

    @Test
    public void aLayoutMayChooseItsOwnNumberOfRows() {
        int[] layouts = {0};
        toolkit.open(player, Menu.chest(1, "Bag", view -> {
            layouts[0]++;
            view.rows(2);
        }));

        toolkit.scheduler().ticks(5);

        assertEquals(18, player.window().spec().size());
        assertEquals(2, layouts[0]);
    }

    private static Menu profileOf(String name, int votes) {
        return Menu.chest(1, name, view -> {
            MutableState<Integer> count = State.of(votes);
            view.button(0, 0, () -> Item.of(Material.PAPER, "&f" + count.get()), voter -> count.update(value -> value + 1));
        });
    }

    private static final class BrokenWindow implements Window {

        @Override
        public void open() {
        }

        @Override
        public boolean isOpen() {
            return false;
        }

        @Override
        public void slot(int slot, ItemStack stack) {
            throw new NoClassDefFoundError("replaced plugin");
        }

        @Override
        public void title(String title) {
        }

        @Override
        public void property(int id, int value) {
        }
    }
}
