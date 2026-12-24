package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.stream.IntStream;

import static org.junit.Assert.assertEquals;

public class ProgressBarTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void fillsInProportionAndIgnoresClicks() {
        MutableState<Double> progress = State.of(0.0);
        toolkit.open(player, Menu.chest(1, "Smelting", view ->
                view.place(0, 0, ProgressBar.horizontal(4, Item.of(Material.COAL), Item.of(Material.GLASS), progress))));
        assertEquals(0, filled());

        progress.set(0.5);
        toolkit.scheduler().settle();
        assertEquals(2, filled());

        toolkit.click(player, 3);
        assertEquals(2, filled());

        progress.set(1.0);
        toolkit.scheduler().settle();
        assertEquals(4, filled());
    }

    private long filled() {
        return IntStream.range(0, 4).filter(slot -> player.window().material(slot) == Material.COAL).count();
    }
}
