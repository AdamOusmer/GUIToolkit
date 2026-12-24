package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.AsyncState;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class ScrollTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    private static List<Integer> numbers(int count) {
        List<Integer> numbers = new ArrayList<>(count);
        for (int number = 1; number <= count; number++) {
            numbers.add(number);
        }
        return numbers;
    }

    @Test
    public void rejectsRowsWithDifferentCellCounts() {
        MenuView view = toolkit.open(player, Menu.chest(2, "Scroll", layout -> layout.layout("aaa      ", "aa       ")));

        expectFailure(IllegalArgumentException.class, () -> {
            view.scroll('a', numbers(5), value -> Item.of(Material.STONE), (clicker, value) -> { });
        });
    }

    @Test
    public void downAdvancesByOneRowAndUpGoesBack() {
        Scroll<Integer>[] widget = new Scroll[1];
        Menu menu = Menu.chest(3, "Scroll", view -> {
            view.layout("aaaaaaaaa", "aaaaaaaaa", "         ");
            widget[0] = view.scroll('a', numbers(27), value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> { });
        });

        toolkit.open(player, menu);

        assertEquals(0, widget[0].line());
        assertEquals(1, widget[0].lastLine());
        assertEquals("§f1", player.window().name(0));
        assertEquals("§f18", player.window().name(17));

        widget[0].down();
        toolkit.scheduler().settle();

        assertEquals(1, widget[0].line());
        assertEquals("§f10", player.window().name(0));
        assertEquals("§f27", player.window().name(17));

        widget[0].down();
        toolkit.scheduler().settle();
        assertEquals(1, widget[0].line());

        widget[0].up();
        toolkit.scheduler().settle();
        assertEquals(0, widget[0].line());

        widget[0].up();
        toolkit.scheduler().settle();
        assertEquals(0, widget[0].line());
    }

    @Test
    public void upAndDownButtonsDisableAtEachEnd() {
        Menu menu = Menu.chest(3, "Scroll", view -> {
            view.layout("aaaaaaaaa", "aaaaaaaaa", "         ");
            Scroll<Integer> scroll = view.scroll('a', numbers(27), value -> Item.of(Material.STONE), (clicker, value) -> { });
            scroll.up(0, 2, Item.of(Material.ARROW));
            scroll.down(1, 2, Item.of(Material.ARROW));
        });

        toolkit.open(player, menu);

        assertEquals(Material.AIR, player.window().material(18));
        assertEquals(Material.ARROW, player.window().material(19));

        toolkit.click(player, 19);

        assertEquals(Material.ARROW, player.window().material(18));
        assertEquals(Material.AIR, player.window().material(19));
    }

    @Test
    public void loadingShowsAPlaceholderUntilTheAsyncListCompletes() {
        Menu menu = Menu.chest(2, "Scroll", view -> {
            view.layout("aaaaaaaaa", "aaaaaaaaa");
            AsyncState<List<Integer>> source = view.load(Collections.<Integer>emptyList(), () -> numbers(3));
            view.scroll('a', source, value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> { })
                    .loading(Item.of(Material.BARRIER, "&cLoading"));
        });

        toolkit.open(player, menu);
        assertEquals("§cLoading", player.window().name(0));

        toolkit.scheduler().finishAsync();
        assertEquals("§f1", player.window().name(0));
    }

    @Test
    public void scrollingPastEitherEndDoesNothing() {
        Scroll<Integer>[] widget = new Scroll[1];
        Menu menu = Menu.chest(2, "Scroll", view -> {
            view.layout("aaaaaaaaa", "aaaaaaaaa");
            widget[0] = view.scroll('a', numbers(9), value -> Item.of(Material.STONE), (clicker, value) -> { });
        });

        toolkit.open(player, menu);

        assertFalse(widget[0].hasPrevious());
        assertFalse(widget[0].hasNext());
        widget[0].up();
        widget[0].down();
        assertEquals(0, widget[0].line());
    }
}
