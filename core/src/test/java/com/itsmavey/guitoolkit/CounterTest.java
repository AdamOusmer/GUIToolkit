package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CounterTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");
    private final Item item = Item.of(Material.PAPER);

    @Test
    public void leftClickAddsTheDefaultStep() {
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view -> widget[0] = view.counter(0, 0, item, 0, (clicker, value) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(1, widget[0].value());
    }

    @Test
    public void rightClickSubtractsTheDefaultStep() {
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view -> widget[0] = view.counter(0, 0, item, 5, (clicker, value) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.RIGHT);

        assertEquals(4, widget[0].value());
    }

    @Test
    public void shiftClickUsesTheLargerStep() {
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view -> widget[0] = view.counter(0, 0, item, 0, (clicker, value) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.SHIFT_LEFT);

        assertEquals(10, widget[0].value());

        toolkit.click(player, 0, ClickType.SHIFT_RIGHT);
        assertEquals(0, widget[0].value());
    }

    @Test
    public void middleClickDoesNothing() {
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view -> widget[0] = view.counter(0, 0, item, 3, (clicker, value) -> { }));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.MIDDLE);

        assertEquals(3, widget[0].value());
    }

    @Test
    public void rangeClampsTheCurrentAndFutureValues() {
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view -> widget[0] = view.counter(0, 0, item, 9, (clicker, value) -> { }).range(0, 5));

        toolkit.open(player, menu);
        assertEquals(5, widget[0].value());

        toolkit.click(player, 0);

        assertEquals(5, widget[0].value());

        widget[0].value(-100);
        assertEquals(0, widget[0].value());
    }

    @Test
    public void rangeRejectsAMinimumAboveTheMaximum() {
        Counter counter = Counter.of(item, 0);

        expectFailure(IllegalArgumentException.class, () -> counter.range(5, 1));
    }

    @Test
    public void stepRejectsValuesBelowOne() {
        Counter counter = Counter.of(item, 0);

        expectFailure(IllegalArgumentException.class, () -> counter.step(0, 10));
    }

    @Test
    public void onChangeOnlyFiresWhenTheValueActuallyChanges() {
        List<Integer> changes = new ArrayList<>();
        Counter[] widget = new Counter[1];
        Menu menu = Menu.chest(1, "Counter", view ->
                widget[0] = view.counter(0, 0, item, 5, (clicker, value) -> changes.add(value)).range(0, 5));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertTrue(changes.isEmpty());
        assertEquals(5, widget[0].value());

        toolkit.click(player, 0, ClickType.RIGHT);

        assertEquals(Arrays.asList(4), changes);
    }

    @Test
    public void customRenderReplacesTheDefaultLoreLine() {
        Menu menu = Menu.chest(1, "Counter", view -> view.counter(0, 0, item, 7, (clicker, value) -> { })
                .render((base, value) -> base.name("Count: " + value)));

        toolkit.open(player, menu);

        assertEquals("§fCount: 7", player.window().name(0));
        assertTrue(player.window().lore(0).isEmpty());
    }

    @Test
    public void defaultRenderAddsALoreLineWithTheValue() {
        Menu menu = Menu.chest(1, "Counter", view -> view.counter(0, 0, item, 2, (clicker, value) -> { }));

        toolkit.open(player, menu);

        assertEquals(Arrays.asList("§7Current value: §f2"), player.window().lore(0));
    }
}
