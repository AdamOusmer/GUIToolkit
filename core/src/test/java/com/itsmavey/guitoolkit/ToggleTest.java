package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ToggleTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");
    private final Item on = Item.of(Material.DIAMOND);
    private final Item off = Item.of(Material.COAL);

    @Test
    public void startsOffByDefault() {
        Menu menu = Menu.chest(1, "Toggle", view -> view.toggle(0, 0, on, off, (clicker, value) -> { }));

        toolkit.open(player, menu);

        assertEquals(Material.COAL, player.window().material(0));
    }

    @Test
    public void clickFlipsTheValueAndCallsOnChange() {
        List<Boolean> changes = new ArrayList<>();
        Menu menu = Menu.chest(1, "Toggle", view -> view.toggle(0, 0, on, off, (clicker, value) -> changes.add(value)));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Arrays.asList(true), changes);

        toolkit.click(player, 0);

        assertEquals(Material.COAL, player.window().material(0));
        assertEquals(Arrays.asList(true, false), changes);
    }

    @Test
    public void valueCanBeSetWithoutAClick() {
        Toggle[] widget = new Toggle[1];
        Menu menu = Menu.chest(1, "Toggle", view -> widget[0] = view.toggle(0, 0, on, off, (clicker, value) -> { }));

        toolkit.open(player, menu);
        widget[0].value(true);
        toolkit.scheduler().settle();

        assertTrue(widget[0].value());
        assertEquals(Material.DIAMOND, player.window().material(0));
    }

    @Test
    public void lockedIgnoresClicksButNotProgrammaticChanges() {
        Toggle[] widget = new Toggle[1];
        List<Boolean> changes = new ArrayList<>();
        Menu menu = Menu.chest(1, "Toggle", view -> widget[0] = view.toggle(0, 0, on, off, (clicker, value) -> changes.add(value))
                .locked(true));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertFalse(widget[0].value());
        assertTrue(changes.isEmpty());

        widget[0].value(true);
        assertTrue(widget[0].value());
    }

    @Test
    public void followsAnExternalSharedState() {
        MutableState<Boolean> shared = State.of(false);
        Menu menu = Menu.chest(1, "Toggle", view -> view.place(0, 0, Toggle.of(on, off, shared)));

        toolkit.open(player, menu);
        shared.set(true);
        toolkit.scheduler().settle();

        assertEquals(Material.DIAMOND, player.window().material(0));
    }
}
