package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class CycleTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void rejectsAnEmptyOptionList() {
        expectFailure(IllegalArgumentException.class, () -> {
            Cycle.<Material>of(Collections.<Material>emptyList(), option -> Item.of(Material.STONE));
        });
    }

    @Test
    public void startsAtTheFirstOptionByDefault() {
        Menu menu = Menu.chest(1, "Cycle", view -> view.cycle(0, 0,
                Arrays.asList(Material.STONE, Material.DIRT, Material.DIAMOND), Item::of, (clicker, option) -> { }));

        toolkit.open(player, menu);

        assertEquals(Material.STONE, player.window().material(0));
    }

    @Test
    public void leftClickStepsForwardAndWrapsAround() {
        Menu menu = Menu.chest(1, "Cycle", view -> view.cycle(0, 0,
                Arrays.asList(Material.STONE, Material.DIRT, Material.DIAMOND), Item::of, (clicker, option) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        assertEquals(Material.DIRT, player.window().material(0));
        toolkit.click(player, 0);
        assertEquals(Material.DIAMOND, player.window().material(0));
        toolkit.click(player, 0);
        assertEquals(Material.STONE, player.window().material(0));
    }

    @Test
    public void rightClickStepsBackwardAndWrapsAround() {
        Menu menu = Menu.chest(1, "Cycle", view -> view.cycle(0, 0,
                Arrays.asList(Material.STONE, Material.DIRT, Material.DIAMOND), Item::of, (clicker, option) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.RIGHT);

        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void onChangeReceivesTheNewOption() {
        List<Material> changes = new ArrayList<>();
        Menu menu = Menu.chest(1, "Cycle", view -> view.cycle(0, 0,
                Arrays.asList(Material.STONE, Material.DIRT), Item::of, (clicker, option) -> changes.add(option)));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(Arrays.asList(Material.DIRT), changes);
    }

    @Test
    public void valueRejectsAnOptionNotInTheList() {
        Cycle<Material>[] widget = new Cycle[1];
        Menu menu = Menu.chest(1, "Cycle", view -> widget[0] = view.cycle(0, 0,
                Arrays.asList(Material.STONE, Material.DIRT), Item::of, (clicker, option) -> { }));

        toolkit.open(player, menu);

        expectFailure(IllegalArgumentException.class, () -> widget[0].value(Material.DIAMOND));
    }

    @Test
    public void followsAProvidedMutableState() {
        MutableState<Material> shared = State.of(Material.STONE);
        Menu menu = Menu.chest(1, "Cycle", view -> view.place(0, 0,
                Cycle.of(Arrays.asList(Material.STONE, Material.DIRT), Item::of, shared)));

        toolkit.open(player, menu);
        shared.set(Material.DIRT);
        toolkit.scheduler().settle();

        assertEquals(Material.DIRT, player.window().material(0));
    }
}
