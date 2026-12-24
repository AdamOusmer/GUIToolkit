package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TimerTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void aTimerRunsOnlyWhileItsMenuIsVisible() {
        int[] ticks = {0};
        Menu child = Menu.chest(1, "Child", view -> view.back(0, 0));
        Menu parent = Menu.chest(1, "Parent", view -> {
            view.every(1, () -> ticks[0]++);
            view.button(1, 0, Item.of(Material.STONE), p -> view.open(child));
        });

        toolkit.open(player, parent);
        toolkit.scheduler().tick();
        assertEquals(1, ticks[0]);

        toolkit.click(player, 1);
        toolkit.scheduler().ticks(3);
        assertEquals(1, ticks[0]);

        toolkit.click(player, 0);
        toolkit.scheduler().tick();
        assertEquals(2, ticks[0]);
    }

    @Test
    public void pauseStopsATimerAndResumeContinuesIt() {
        int[] ticks = {0};
        Timer[] timer = new Timer[1];
        Menu menu = Menu.chest(1, "Shop", view -> timer[0] = view.every(1, () -> ticks[0]++));

        toolkit.open(player, menu);
        toolkit.scheduler().tick();
        assertEquals(1, ticks[0]);

        timer[0].pause();
        toolkit.scheduler().ticks(3);
        assertEquals(1, ticks[0]);

        timer[0].resume();
        toolkit.scheduler().tick();
        assertEquals(2, ticks[0]);
    }

    @Test
    public void changingTheIntervalRestartsTheCount() {
        int[] ticks = {0};
        Timer[] timer = new Timer[1];
        Menu menu = Menu.chest(1, "Shop", view -> timer[0] = view.every(5, () -> ticks[0]++));

        toolkit.open(player, menu);
        toolkit.scheduler().ticks(3);
        assertEquals(0, ticks[0]);

        timer[0].every(2);
        toolkit.scheduler().ticks(1);
        assertEquals(0, ticks[0]);

        toolkit.scheduler().ticks(1);
        assertEquals(1, ticks[0]);
    }

    @Test
    public void aThrowingTimerStopsAloneAndIsLoggedOnce() {
        int[] ticks = {0};
        Menu menu = Menu.chest(1, "Shop", view -> {
            view.every(1, () -> {
                throw new IllegalStateException("boom");
            });
            view.every(1, () -> ticks[0]++);
        });

        toolkit.open(player, menu);
        toolkit.scheduler().ticks(5);

        assertEquals(1, toolkit.problems().size());
        assertEquals(5, ticks[0]);
    }

    @Test
    public void theSharedClockStopsWhenNothingIsTicking() {
        Menu menu = Menu.chest(1, "Shop", view -> view.every(1, () -> { }));
        toolkit.open(player, menu);

        assertEquals(1, toolkit.scheduler().repeatingTasks());

        toolkit.escape(player);

        assertEquals(0, toolkit.scheduler().repeatingTasks());
    }

    @Test
    public void afterRunsOnceTheDelayHasPassedWhileTheMenuIsOpen() {
        int[] runs = {0};
        Menu menu = Menu.chest(1, "Shop", view -> view.after(5, () -> runs[0]++));

        toolkit.open(player, menu);
        toolkit.scheduler().ticks(4);
        assertEquals(0, runs[0]);

        toolkit.scheduler().ticks(1);
        assertEquals(1, runs[0]);
    }

    @Test
    public void afterDoesNothingWhenTheMenuHasAlreadyClosed() {
        int[] runs = {0};
        Menu menu = Menu.chest(1, "Shop", view -> view.after(5, () -> runs[0]++));

        toolkit.open(player, menu);
        toolkit.escape(player);
        toolkit.scheduler().ticks(5);

        assertEquals(0, runs[0]);
        assertTrue(toolkit.problems().isEmpty());
    }
}
