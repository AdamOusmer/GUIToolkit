package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class TabsTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void buildingWithoutAnyTabAddedFails() {
        Menu menu = Menu.chest(1, "Tabs", view -> view.place(0, 0, Tabs.of(1, 1)));

        toolkit.open(player, menu);

        assertEquals(1, toolkit.problems().size());
    }

    @Test
    public void theFirstTabIsShownByDefault() {
        Tabs tabs = Tabs.of(1, 1)
                .add(pane -> pane.item(0, 0, Item.of(Material.DIAMOND)))
                .add(pane -> pane.item(0, 0, Item.of(Material.COAL)));
        Menu menu = Menu.chest(1, "Tabs", view -> view.place(0, 0, tabs));

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void selectingATabBuildsItLazilyAndHidesTheOldOne() {
        int[] builds = {0, 0};
        Tabs tabs = Tabs.of(1, 1)
                .add(pane -> {
                    builds[0]++;
                    pane.item(0, 0, Item.of(Material.DIAMOND));
                })
                .add(pane -> {
                    builds[1]++;
                    pane.item(0, 0, Item.of(Material.COAL));
                });
        Menu menu = Menu.chest(1, "Tabs", view -> view.place(0, 0, tabs));

        toolkit.open(player, menu);
        assertEquals(1, builds[0]);
        assertEquals(0, builds[1]);

        tabs.select(1);
        toolkit.scheduler().settle();

        assertEquals(1, builds[0]);
        assertEquals(1, builds[1]);
        assertEquals(Material.COAL, player.window().material(0));

        tabs.select(0);
        toolkit.scheduler().settle();

        assertEquals(1, builds[0]);
        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void selectingADisabledTabFails() {
        Tabs tabs = Tabs.of(1, 1)
                .add(pane -> pane.item(0, 0, Item.of(Material.DIAMOND)))
                .add(pane -> pane.item(0, 0, Item.of(Material.COAL)));
        Menu menu = Menu.chest(1, "Tabs", view -> view.place(0, 0, tabs));

        toolkit.open(player, menu);
        tabs.enabled(1, false);

        expectFailure(IllegalStateException.class, () -> tabs.select(1));
    }

    @Test
    public void disablingTheSelectedTabFails() {
        Tabs tabs = Tabs.of(1, 1)
                .add(pane -> pane.item(0, 0, Item.of(Material.DIAMOND)))
                .add(pane -> pane.item(0, 0, Item.of(Material.COAL)));
        Menu menu = Menu.chest(1, "Tabs", view -> view.place(0, 0, tabs));

        toolkit.open(player, menu);

        expectFailure(IllegalStateException.class, () -> tabs.enabled(0, false));
    }

    @Test
    public void theTabButtonShowsActiveOrInactiveAndSelectsOnClick() {
        Tabs tabs = Tabs.of(1, 1)
                .add(pane -> pane.item(0, 0, Item.of(Material.DIAMOND)))
                .add(pane -> pane.item(0, 0, Item.of(Material.COAL)));
        Menu menu = Menu.chest(1, "Tabs", view -> {
            view.place(0, 0, tabs);
            view.place(1, 0, tabs.button(0, Item.of(Material.GOLD_INGOT), Item.of(Material.IRON_INGOT)));
            view.place(2, 0, tabs.button(1, Item.of(Material.GOLD_INGOT), Item.of(Material.IRON_INGOT)));
        });

        toolkit.open(player, menu);

        assertEquals(Material.GOLD_INGOT, player.window().material(1));
        assertEquals(Material.IRON_INGOT, player.window().material(2));

        toolkit.click(player, 2);

        assertEquals(Material.IRON_INGOT, player.window().material(1));
        assertEquals(Material.GOLD_INGOT, player.window().material(2));
        assertEquals(Material.COAL, player.window().material(0));
        assertEquals(1, tabs.selected());
    }
}
