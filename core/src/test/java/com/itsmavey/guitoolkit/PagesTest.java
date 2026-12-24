package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.AsyncState;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class PagesTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void anEmptyListHasOneEmptyPage() {
        Pages<Integer>[] widget = new Pages[1];
        Menu menu = Menu.chest(1, "Pages", view -> widget[0] =
                view.pages(State.fixed(Collections.<Integer>emptyList()), value -> Item.of(Material.STONE), (clicker, value) -> { }));

        toolkit.open(player, menu);

        assertEquals(0, widget[0].page());
        assertEquals(1, widget[0].count());
        assertFalse(widget[0].hasNext());
        assertFalse(widget[0].hasPrevious());
        for (int slot = 0; slot < 9; slot++) {
            assertEquals(Material.AIR, player.window().material(slot));
        }
    }

    @Test
    public void aListTheSizeOfOnePageHasExactlyOnePage() {
        Pages<Integer>[] widget = new Pages[1];
        List<Integer> items = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9);
        Menu menu = Menu.chest(1, "Pages", view -> widget[0] =
                view.pages(State.fixed(items), value -> Item.of(Material.STONE), (clicker, value) -> { }));

        toolkit.open(player, menu);

        assertEquals(1, widget[0].count());
        assertFalse(widget[0].hasNext());
    }

    @Test
    public void oneItemMoreThanOnePageAddsASecondPageWithJustThatItem() {
        Pages<Integer>[] widget = new Pages[1];
        List<Integer> items = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> clicked = new ArrayList<>();
        Menu menu = Menu.chest(1, "Pages", view -> widget[0] = view.pages(State.fixed(items),
                value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> clicked.add(value)));

        toolkit.open(player, menu);

        assertEquals(2, widget[0].count());
        assertEquals(Material.STONE, player.window().material(8));

        widget[0].next();
        toolkit.scheduler().settle();

        assertEquals("§f10", player.window().name(0));
        assertEquals(Material.AIR, player.window().material(1));

        toolkit.click(player, 0);
        toolkit.click(player, 1);

        assertEquals(Collections.singletonList(10), clicked);
    }

    @Test
    public void thePositionClampsWhenTheListShrinks() {
        MutableState<List<Integer>> items =
                State.of(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18)));
        Pages<Integer>[] widget = new Pages[1];
        Menu menu = Menu.chest(1, "Pages", view -> widget[0] =
                view.pages(items, value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> { }));

        toolkit.open(player, menu);
        widget[0].page(1);
        assertEquals(1, widget[0].page());

        items.set(new ArrayList<>(Arrays.asList(1, 2, 3)));
        toolkit.scheduler().settle();

        assertEquals(0, widget[0].page());
        assertEquals(1, widget[0].count());
    }

    @Test
    public void aDynamicListIsReadOnceEveryDrawingPassNoMatterHowManyCellsItFills() {
        int[] reads = {0};
        State<List<Integer>> items = () -> {
            reads[0]++;
            return Arrays.asList(1, 2, 3, 4, 5);
        };
        Menu menu = Menu.chest(1, "Pages", layout ->
                layout.pages(items, value -> Item.of(Material.STONE), (clicker, value) -> { }));

        MenuView view = toolkit.open(player, menu);
        assertEquals(1, reads[0]);

        view.refresh();
        toolkit.scheduler().settle();

        assertEquals(2, reads[0]);
    }

    @Test
    public void loadingShowsAPlaceholderUntilTheAsyncListCompletes() {
        Menu menu = Menu.chest(1, "Pages", view -> {
            AsyncState<List<Integer>> source = view.load(Collections.<Integer>emptyList(), () -> Arrays.asList(1, 2, 3));
            view.pages(source, value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> { })
                    .loading(Item.of(Material.BARRIER, "&cLoading"));
        });

        toolkit.open(player, menu);

        assertEquals("§cLoading", player.window().name(0));

        toolkit.scheduler().finishAsync();

        assertEquals("§f1", player.window().name(0));
    }

    @Test
    public void toolbarAddsPreviousPageIndicatorAndNext() {
        Pages<Integer>[] widget = new Pages[1];
        List<Integer> items = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        Menu menu = Menu.chest(2, "Pages", view -> {
            view.layout("ppppppppp", "         ");
            widget[0] = view.pages('p', items, value -> Item.of(Material.STONE, "&f" + value), (clicker, value) -> { }).toolbar(1);
        });

        toolkit.open(player, menu);

        assertEquals(toolkit.menus().text(player.handle(), Translations.PAGE, 1, 2), player.window().name(13));

        toolkit.click(player, 17);

        assertEquals(toolkit.menus().text(player.handle(), Translations.PAGE, 2, 2), player.window().name(13));
        assertEquals(Material.AIR, player.window().material(17));

        toolkit.click(player, 9);

        assertEquals(toolkit.menus().text(player.handle(), Translations.PAGE, 1, 2), player.window().name(13));
        assertEquals(Material.AIR, player.window().material(9));
    }

    @Test
    public void aButtonMayLookLikeThePageItLeadsTo() {
        Menu menu = Menu.chest(1, "Pages", view -> {
            view.layout("p<>      ");
            Pages<Integer> pages = view.pages('p', Arrays.asList(1, 2, 3), value -> Item.of(Material.STONE), (clicker, value) -> { });
            pages.previous(1, 0, page -> Item.of(Material.ARROW, "&fTo " + page), Item.of(Material.GLASS));
            pages.next(2, 0, page -> Item.of(Material.ARROW, "&fTo " + page), Item.of(Material.GLASS));
        });
        toolkit.open(player, menu);
        assertEquals(Material.GLASS, player.window().material(1));
        assertEquals("§fTo 2", player.window().name(2));

        toolkit.click(player, 2);
        assertEquals("§fTo 1", player.window().name(1));
        assertEquals("§fTo 3", player.window().name(2));

        toolkit.click(player, 2);
        toolkit.click(player, 2);
        assertEquals("§fTo 2", player.window().name(1));
        assertEquals(Material.GLASS, player.window().material(2));
    }

    @Test
    public void aSharedToolbarReplacesOnlyTheRolesItKnows() {
        Toolbar numbers = (role, page, pages) ->
                role == Toolbar.Role.PAGE ? Item.of(Material.BOOK, "&f" + page + " of " + pages) : null;
        Menu menu = Menu.chest(2, "Pages", view -> {
            view.layout("p        ", "         ");
            view.pages('p', Arrays.asList(1, 2), value -> Item.of(Material.STONE), (clicker, value) -> { }).toolbar(1, numbers);
        });

        toolkit.open(player, menu);

        assertEquals("§f1 of 2", player.window().name(13));
        assertEquals(toolkit.menus().text(player.handle(), Translations.NEXT_PAGE), player.window().name(17));
    }

    @Test
    public void thePageSizeIsTheNumberOfFreeCells() {
        Pages<Integer>[] widget = new Pages[1];
        toolkit.open(player, Menu.chest(1, "Pages", view -> {
            view.item(0, 0, Item.of(Material.GLASS));
            view.item(8, 0, Item.of(Material.GLASS));
            widget[0] = view.pages(State.fixed(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8)),
                    value -> Item.of(Material.STONE), (clicker, value) -> { });
        }));

        assertEquals(2, widget[0].count());
    }

    @Test
    public void twoListsTurnTheirPagesSeparatelyAndAFixedSlotStays() {
        List<Pages<Integer>> lists = new ArrayList<>();
        toolkit.open(player, Menu.chest(1, "Pages", view -> {
            view.layout("a b      ");
            view.item(1, 0, Item.of(Material.GLASS));
            for (char key : new char[]{'a', 'b'}) {
                lists.add(view.pages(key, Arrays.asList(1, 2, 3), value -> Item.of(Material.STONE, "&f" + value),
                        (clicker, value) -> { }));
            }
        }));

        lists.get(1).next();
        toolkit.scheduler().settle();

        assertEquals("§f1", player.window().name(0));
        assertEquals(Material.GLASS, player.window().material(1));
        assertEquals("§f2", player.window().name(2));
    }
}
