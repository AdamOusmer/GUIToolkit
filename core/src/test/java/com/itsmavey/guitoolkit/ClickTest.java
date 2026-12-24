package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ClickTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void leftRightShiftAndMiddleClicksReachTheButtonByDefault() {
        List<ClickType> seen = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), (p, click) -> seen.add(click.type())));
        toolkit.open(player, menu);

        for (ClickType type : new ClickType[]{ClickType.LEFT, ClickType.RIGHT, ClickType.SHIFT_LEFT,
                ClickType.SHIFT_RIGHT, ClickType.MIDDLE}) {
            toolkit.click(player, 0, type);
        }

        assertEquals(Arrays.asList(ClickType.LEFT, ClickType.RIGHT, ClickType.SHIFT_LEFT, ClickType.SHIFT_RIGHT, ClickType.MIDDLE), seen);
    }

    @Test
    public void numberKeyAndDropClicksDoNothingByDefault() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++));
        toolkit.open(player, menu);

        toolkit.numberKey(player, 0, 3);
        toolkit.click(player, 0, ClickType.DROP);
        toolkit.click(player, 0, ClickType.CONTROL_DROP);

        assertEquals(0, clicks[0]);
    }

    @Test
    public void aFastDoubleClickCountsAsTwoClicksNotThree() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++));
        toolkit.open(player, menu);

        toolkit.doubleClick(player, 0);

        assertEquals(2, clicks[0]);
    }

    @Test
    public void aClickInTheMenuIsAlwaysCancelled() {
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), player -> { }));
        toolkit.open(player, menu);

        assertTrue(toolkit.click(player, 0, ClickType.LEFT));
    }

    @Test
    public void aWidgetThatAcceptsAClickTypeWinsOverAMenuWideDeny() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.deny(ClickType.LEFT);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++).accept(ClickType.LEFT);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(1, clicks[0]);
    }

    @Test
    public void aWidgetThatIgnoresAClickTypeWinsOverAMenuWideAllow() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.allow(ClickType.RIGHT);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++).ignore(ClickType.RIGHT);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.RIGHT);

        assertEquals(0, clicks[0]);
    }

    @Test
    public void aMenuWideAllowEnablesAClickTypeTheWidgetDoesNotMention() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.allow(ClickType.NUMBER_KEY);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.numberKey(player, 0, 0);

        assertEquals(1, clicks[0]);
    }

    @Test
    public void aMenuWideDenyBlocksAClickTypeThatIsUsuallyAllowed() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.deny(ClickType.LEFT);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(0, clicks[0]);
    }

    @Test
    public void anywhereHandlerSeesTheClickBeforeTheWidgetDoes() {
        List<String> order = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.onClick((p, click) -> order.add("anywhere"));
            view.button(0, 0, Item.of(Material.STONE), p -> order.add("widget"));
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(Arrays.asList("anywhere", "widget"), order);
    }

    @Test
    public void aFailingAnywhereHandlerIsIsolatedFromTheOthers() {
        List<String> order = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.onClick((p, click) -> {
                throw new IllegalStateException("boom");
            });
            view.onClick((p, click) -> order.add("second"));
        });
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 0, ClickType.LEFT);

        assertTrue(cancelled);
        assertEquals(Arrays.asList("second"), order);
        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void aFailingWidgetHandlerIsLoggedAndTheClickIsStillCancelled() {
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), player -> {
            throw new IllegalStateException("boom");
        }));
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 0, ClickType.LEFT);

        assertTrue(cancelled);
        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void aSecondClickDuringTheCooldownIsIgnored() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.cooldown(1200);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0, ClickType.LEFT);
        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(1, clicks[0]);
    }

    @Test
    public void onlyAnItemThatReactsStartsTheCooldown() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.cooldown(5);
            view.item(1, 0, Item.of(Material.GLASS));
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 1, ClickType.LEFT);
        toolkit.click(player, 2, ClickType.LEFT);
        toolkit.click(player, 0, ClickType.LEFT);

        assertEquals(1, clicks[0]);
    }

    @Test
    public void anOutsideClickIsNotCancelledAndReachesTheOutsideHandler() {
        List<String> seen = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.onOutsideClick(p -> seen.add("outside"));
            view.button(0, 0, Item.of(Material.STONE), p -> seen.add("widget"));
        });
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, -999, ClickType.LEFT);

        assertFalse(cancelled);
        assertEquals(Arrays.asList("outside"), seen);
    }

    @Test
    public void aClickOnASlotWhoseElementWasRemovedInTheSameTickDoesNothing() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), p -> {
            clicks[0]++;
            view.clear(0, 0);
        }));
        toolkit.open(player, menu);

        toolkit.clickWithoutSettling(player, 0, ClickType.LEFT, -1);
        toolkit.clickWithoutSettling(player, 0, ClickType.LEFT, -1);

        assertEquals(1, clicks[0]);
    }

    @Test
    public void anAllowedInventoryActionIsNotEnoughWithoutAnAllowedClickType() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.allow(InventoryAction.HOTBAR_SWAP);
            view.button(0, 0, Item.of(Material.STONE), player -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.numberKey(player, 0, 0);

        assertEquals(0, clicks[0]);
    }

    @Test
    public void aClickPassesTheMenuThenThePanesAroundItThenTheButton() {
        List<String> seen = new ArrayList<>();
        Menu menu = Menu.chest(2, "Shop", view -> {
            view.onClick((p, click) -> seen.add("anywhere"));
            view.onMenuClick((p, click) -> seen.add("menu"));
            view.onPlayerInventoryClick((p, click) -> seen.add("player"));
            Pane outer = view.pane(0, 0, 3, 2);
            outer.onClick((p, click) -> seen.add("outer"));
            Pane inner = outer.pane(1, 0, 1, 1);
            inner.onClick((p, click) -> seen.add("inner"));
            inner.button(0, 0, Item.of(Material.STONE), p -> seen.add("button"));
        });
        toolkit.open(player, menu);

        toolkit.click(player, 1);
        assertEquals(Arrays.asList("anywhere", "menu", "outer", "inner", "button"), seen);

        seen.clear();
        toolkit.click(player, 0);
        assertEquals(Arrays.asList("anywhere", "menu", "outer"), seen);

        seen.clear();
        toolkit.click(player, 5);
        assertEquals(Arrays.asList("anywhere", "menu"), seen);

        seen.clear();
        toolkit.click(player, 18);
        assertEquals(Arrays.asList("anywhere", "player"), seen);
    }

    @Test
    public void onlyTheTopmostVisiblePaneSeesAClick() {
        List<String> seen = new ArrayList<>();
        Pane[] dialog = new Pane[1];
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.pane(0, 0, 9, 1).onClick((p, click) -> seen.add("list"));
            dialog[0] = view.pane(0, 0, 9, 1);
            dialog[0].onClick((p, click) -> seen.add("dialog"));
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0);
        dialog[0].visible(false);
        toolkit.click(player, 0);

        assertEquals(Arrays.asList("dialog", "list"), seen);
    }

    @Test
    public void aFailingPaneHandlerDoesNotKeepTheClickFromTheButton() {
        int[] clicks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            Pane pane = view.pane(0, 0, 1, 1);
            pane.onClick((p, click) -> {
                throw new IllegalStateException("boom");
            });
            pane.button(0, 0, Item.of(Material.STONE), p -> clicks[0]++);
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0);

        assertEquals(1, clicks[0]);
        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void nothingElseSeesAClickThatAlreadyClosesTheMenu() {
        List<String> seen = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.onMenuClick((p, click) -> view.close());
            Pane pane = view.pane(0, 0, 1, 1);
            pane.onClick((p, click) -> seen.add("pane"));
            pane.button(0, 0, Item.of(Material.STONE), p -> seen.add("button"));
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0);

        assertTrue(seen.isEmpty());
    }
}
