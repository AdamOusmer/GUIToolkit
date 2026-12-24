package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class RevealTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void rowsStepsThroughEachRowLeftToRight() {
        List<List<Integer>> steps = Reveal.rows().steps(3, 2);

        assertEquals(Arrays.asList(Arrays.asList(0, 1, 2), Arrays.asList(3, 4, 5)), steps);
    }

    @Test
    public void columnsStepsThroughEachColumnTopToBottom() {
        List<List<Integer>> steps = Reveal.columns().steps(3, 2);

        assertEquals(Arrays.asList(Arrays.asList(0, 3), Arrays.asList(1, 4), Arrays.asList(2, 5)), steps);
    }

    @Test
    public void cellByCellVisitsOneCellPerStepInReadingOrder() {
        List<List<Integer>> steps = Reveal.cellByCell().steps(3, 2);

        assertEquals(Arrays.asList(Arrays.asList(0), Arrays.asList(1), Arrays.asList(2),
                Arrays.asList(3), Arrays.asList(4), Arrays.asList(5)), steps);
    }

    @Test
    public void snakeAlternatesDirectionOnEveryOtherRow() {
        List<List<Integer>> steps = Reveal.snake().steps(3, 2);

        assertEquals(Arrays.asList(Arrays.asList(0), Arrays.asList(1), Arrays.asList(2),
                Arrays.asList(5), Arrays.asList(4), Arrays.asList(3)), steps);
    }

    @Test
    public void randomVisitsEveryCellExactlyOnce() {
        List<List<Integer>> steps = Reveal.random().steps(3, 2);

        assertEquals(6, steps.size());
        Set<Integer> seen = new HashSet<>();
        for (List<Integer> step : steps) {
            assertEquals(1, step.size());
            seen.add(step.get(0));
        }
        assertEquals(new HashSet<>(Arrays.asList(0, 1, 2, 3, 4, 5)), seen);
    }

    @Test
    public void everyRejectsTicksBelowOne() {
        expectFailure(IllegalArgumentException.class, () -> Reveal.rows().every(0));
    }

    @Test
    public void defaultsToOneTickAndNoSound() {
        Reveal reveal = Reveal.rows();

        assertEquals(1, reveal.interval());
        assertNull(reveal.sound());
    }

    @Test
    public void revealHidesEverythingThenUncoversItRowByRow() {
        Menu menu = Menu.chest(2, "Reveal", view -> {
            view.item(0, 0, Item.of(Material.DIAMOND));
            view.item(0, 1, Item.of(Material.COAL));
        });

        toolkit.open(player, menu);
        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.COAL, player.window().material(9));

        MenuView view = toolkit.view(player);
        view.reveal(Reveal.rows().every(1));
        toolkit.scheduler().settle();

        assertEquals(Material.AIR, player.window().material(0));
        assertEquals(Material.AIR, player.window().material(9));

        toolkit.scheduler().ticks(1);
        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.AIR, player.window().material(9));

        toolkit.scheduler().ticks(1);
        assertEquals(Material.COAL, player.window().material(9));
    }

    @Test
    public void clicksAreIgnoredWhileRevealingAndWorkAgainOnceDone() {
        int[] clicks = {0};
        Menu menu = Menu.chest(2, "Reveal", view -> view.button(0, 0, Item.of(Material.DIAMOND), player -> clicks[0]++));

        toolkit.open(player, menu);

        MenuView view = toolkit.view(player);
        view.reveal(Reveal.rows().every(1));
        toolkit.scheduler().tick();

        boolean cancelled = toolkit.click(player, 0);
        assertTrue(cancelled);
        assertEquals(0, clicks[0]);

        toolkit.scheduler().tick();
        toolkit.click(player, 0);
        assertEquals(1, clicks[0]);
    }

    @Test
    public void everyStepPlaysItsSound() {
        MenuView view = toolkit.open(player, Menu.chest(2, "Reveal", layout -> layout.fill(Item.of(Material.DIAMOND))));

        view.reveal(Reveal.rows().every(1).sound(Sound.CLICK));
        toolkit.scheduler().ticks(5);

        assertEquals(Arrays.asList(Sound.CLICK, Sound.CLICK), player.sounds());
    }
}
