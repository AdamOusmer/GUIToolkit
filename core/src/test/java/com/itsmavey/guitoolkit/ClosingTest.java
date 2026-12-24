package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ClosingTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void closeOnAViewAlreadyLeftDoesNothingToTheNewerRequest() {
        Menu child = Menu.chest(1, "Child", view -> { });
        Menu parent = Menu.chest(1, "Parent", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.open(child)));

        MenuView parentView = toolkit.open(player, parent);
        toolkit.click(player, 0);
        assertEquals("Child", player.window().title());

        parentView.close();
        toolkit.scheduler().settle();

        assertEquals("Child", player.window().title());
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void clicksAfterANavigationRequestInTheSameTickAreIgnored() {
        int[] purchases = {0};
        Menu receipt = Menu.chest(1, "Receipt", view -> { });
        Menu shop = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.DIAMOND), p -> {
            purchases[0]++;
            view.open(receipt);
        }));

        toolkit.open(player, shop);
        toolkit.clickWithoutSettling(player, 0, ClickType.LEFT, -1);
        toolkit.clickWithoutSettling(player, 0, ClickType.LEFT, -1);
        toolkit.clickWithoutSettling(player, 0, ClickType.DOUBLE_CLICK, -1);
        toolkit.scheduler().settle();

        assertEquals(1, purchases[0]);
        assertEquals("Receipt", player.window().title());
    }

    @Test
    public void closeableFalseReopensAfterEscape() {
        Menu menu = Menu.chest(1, "Sticky", view -> view.closeable(false));
        toolkit.open(player, menu);

        toolkit.escape(player);

        assertEquals("Sticky", player.window().title());
    }

    @Test
    public void closeableFalseDoesNotReopenAfterClose() {
        Menu menu = Menu.chest(1, "Sticky", view -> view.closeable(false));
        MenuView view = toolkit.open(player, menu);

        view.close();
        toolkit.scheduler().settle();

        assertNull(toolkit.view(player));
    }

    @Test
    public void closeableFalseDoesNotReopenAfterQuit() {
        List<String> events = new ArrayList<>();
        Menu menu = Menu.chest(1, "Sticky", view -> {
            view.closeable(false);
            view.onClose(p -> events.add("closed"));
        });
        toolkit.open(player, menu);

        toolkit.quit(player);

        assertNull(player.window());
        assertEquals(Arrays.asList("closed"), events);
    }

    @Test
    public void closeableFalseDoesNotReopenAfterShutdown() {
        Menu menu = Menu.chest(1, "Sticky", view -> view.closeable(false));
        toolkit.open(player, menu);

        toolkit.menus().shutdown();
        toolkit.scheduler().settle();

        assertNull(player.window());
    }

    @Test
    public void closeableFalseDoesNotReopenOverAWindowAnotherPluginOpened() {
        Menu menu = Menu.chest(1, "Sticky", view -> view.closeable(false));
        toolkit.open(player, menu);

        player.close();
        player.openOther(InventoryType.HOPPER);
        toolkit.scheduler().settle();

        assertNull(toolkit.view(player));
    }

    @Test
    public void backOnEscapeGoesToThePreviousMenu() {
        Menu child = Menu.chest(1, "Child", view -> view.backOnEscape());
        Menu parent = Menu.chest(1, "Parent", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.open(child)));

        toolkit.open(player, parent);
        toolkit.click(player, 0);
        assertEquals("Child", player.window().title());

        toolkit.escape(player);

        assertEquals("Parent", player.window().title());
    }

    @Test
    public void closeWhenClosesOnceTheConditionBecomesTrue() {
        boolean[] condition = {false};
        Menu menu = Menu.chest(1, "Watchful", view -> view.closeWhen(() -> condition[0]));

        toolkit.open(player, menu);
        toolkit.scheduler().tick();
        assertEquals("Watchful", player.window().title());

        condition[0] = true;
        toolkit.scheduler().tick();

        assertNull(toolkit.view(player));
    }

    @Test
    public void quittingRunsTheCloseHookOnce() {
        List<String> events = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.onClose(p -> events.add("closed")));
        toolkit.open(player, menu);

        toolkit.quit(player);

        assertEquals(Arrays.asList("closed"), events);
    }

    @Test
    public void shutdownClosesEveryOpenMenu() {
        TestPlayer bob = toolkit.player("Bob");
        Menu menu = Menu.chest(1, "Shop", view -> { });
        toolkit.open(player, menu);
        toolkit.open(bob, menu);

        toolkit.menus().shutdown();

        assertNull(player.window());
        assertNull(bob.window());
    }

    @Test
    public void shutdownWithACloseHookThatOpensAnotherMenuDoesNothing() {
        Menu other = Menu.chest(1, "Other", view -> { });
        Menu menu = Menu.chest(1, "Shop", view -> view.onClose(p -> toolkit.menus().open(player.handle(), other)));
        toolkit.open(player, menu);

        toolkit.menus().shutdown();
        toolkit.scheduler().settle();

        assertNull(player.window());
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void aDeadPlayerDropsTheItemOnTheirCursor() {
        toolkit.open(player, Menu.chest(1, "Shop", view -> { }));
        player.cursor(new ItemStack(Material.DIRT, 5));

        toolkit.die(player);

        assertEquals(Arrays.asList(new ItemStack(Material.DIRT, 5)), player.dropped());
        assertNull(player.inventory().getItem(0));
    }
}
