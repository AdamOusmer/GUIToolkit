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
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ButtonTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void rendersTheGivenItem() {
        Menu menu = Menu.chest(1, "Button", view -> view.item(0, 0, Item.of(Material.DIAMOND, "&bShiny")));

        toolkit.open(player, menu);

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals("§bShiny", player.window().name(0));
    }

    @Test
    public void callsTheBiConsumerWithThePlayerAndTheClick() {
        int[] slot = {-1};
        boolean[] wasLeft = {false};
        Menu menu = Menu.chest(1, "Button", view -> view.button(0, 0, Item.of(Material.STONE), (clicker, click) -> {
            slot[0] = click.slot();
            wasLeft[0] = click.isLeft();
        }));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(0, slot[0]);
        assertTrue(wasLeft[0]);
    }

    @Test
    public void callsTheConsumerOverloadWithOnlyThePlayer() {
        int[] calls = {0};
        Menu menu = Menu.chest(1, "Button", view -> view.button(0, 0, Item.of(Material.STONE), clicker -> calls[0]++));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(1, calls[0]);
    }

    @Test
    public void ignoresADoubleClickByDefault() {
        int[] calls = {0};
        Menu menu = Menu.chest(1, "Button", view -> view.button(0, 0, Item.of(Material.STONE), clicker -> calls[0]++));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.DOUBLE_CLICK);

        assertEquals(0, calls[0]);
    }

    @Test
    public void acceptAllowsAClickTypeThatWasIgnoredByDefault() {
        int[] calls = {0};
        Menu menu = Menu.chest(1, "Button", view ->
                view.place(0, 0, Button.of(Item.of(Material.STONE)).onClick(clicker -> calls[0]++).accept(ClickType.DOUBLE_CLICK)));

        toolkit.open(player, menu);
        toolkit.click(player, 0, ClickType.DOUBLE_CLICK);

        assertEquals(1, calls[0]);
    }

    @Test
    public void ignoreDeniesAClickTypeThatWasAllowedByDefault() {
        int[] calls = {0};
        Menu menu = Menu.chest(1, "Button", view ->
                view.place(0, 0, Button.of(Item.of(Material.STONE)).onClick(clicker -> calls[0]++).ignore(ClickType.LEFT)));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(0, calls[0]);
    }

    @Test
    public void onClickAsyncIgnoresClicksWhileBusyAndShowsTheBusyItem() {
        int[] runs = {0};
        CompletableFuture<Void> work = new CompletableFuture<>();
        Menu menu = Menu.chest(1, "Button", view -> view.place(0, 0, Button.of(Item.of(Material.STONE, "&aReady"))
                .onClickAsync(Item.of(Material.STONE, "&7Busy"), clicker -> {
                    runs[0]++;
                    return work;
                })));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(1, runs[0]);
        assertEquals("§7Busy", player.window().name(0));

        toolkit.click(player, 0);
        assertEquals(1, runs[0]);

        work.complete(null);
        toolkit.scheduler().settle();

        assertEquals("§aReady", player.window().name(0));
        toolkit.click(player, 0);
        assertEquals(2, runs[0]);
    }

    @Test
    public void aConcurrentButtonStartsWorkWhileEarlierWorkIsRunning() {
        List<CompletableFuture<Void>> started = new ArrayList<>();
        Menu menu = Menu.chest(1, "Button", view -> view.place(0, 0, Button.of(Item.of(Material.STONE, "&aReady"))
                .concurrent()
                .onClickAsync(Item.of(Material.STONE, "&7Busy"), clicker -> {
                    started.add(new CompletableFuture<>());
                    return started.get(started.size() - 1);
                })));
        toolkit.open(player, menu);

        toolkit.click(player, 0);
        toolkit.click(player, 0);
        assertEquals(2, started.size());

        started.get(0).complete(null);
        toolkit.scheduler().settle();
        assertEquals("§7Busy", player.window().name(0));

        started.get(1).complete(null);
        toolkit.scheduler().settle();
        assertEquals("§aReady", player.window().name(0));
    }

    @Test
    public void onClickAsyncRecoversAfterAFailureAndReportsIt() {
        CompletableFuture<Void> work = new CompletableFuture<>();
        Menu menu = Menu.chest(1, "Button", view -> view.place(0, 0, Button.of(Item.of(Material.STONE))
                .onClickAsync(Item.of(Material.GLASS), clicker -> work)));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        work.completeExceptionally(new RuntimeException("boom"));
        toolkit.scheduler().settle();

        assertEquals(1, toolkit.problems().size());
        assertEquals(Material.STONE, player.window().material(0));
    }

    @Test
    public void onClickAsyncRecoversWhenTheWorkCannotStart() {
        Menu menu = Menu.chest(1, "Button", view -> view.place(0, 0, Button.of(Item.of(Material.STONE))
                .onClickAsync(Item.of(Material.GLASS), clicker -> {
                    throw new NoClassDefFoundError("replaced plugin");
                })));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        assertEquals(1, toolkit.problems().size());
        assertEquals(Material.STONE, player.window().material(0));
    }

    @Test
    public void refreshEveryRedrawsOnATimerOnlyWhenDue() {
        int[] value = {0};
        Menu menu = Menu.chest(1, "Button", view ->
                view.place(0, 0, Button.of(() -> Item.of(Material.STONE, "&f" + value[0])).refreshEvery(3)));

        toolkit.open(player, menu);
        int before = player.window().writes();

        value[0] = 1;
        toolkit.scheduler().ticks(2);
        assertEquals(before, player.window().writes());
        assertEquals("§f0", player.window().name(0));

        toolkit.scheduler().ticks(1);
        assertEquals(before + 1, player.window().writes());
        assertEquals("§f1", player.window().name(0));
    }

    @Test
    public void aRemovedButtonStopsRefreshing() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Button",
                layout -> layout.item(0, 0, Item.of(Material.STONE)).refreshEvery(1)));
        assertEquals(1, toolkit.scheduler().repeatingTasks());

        view.clear(0, 0);
        toolkit.scheduler().tick();

        assertEquals(0, toolkit.scheduler().repeatingTasks());
    }

    @Test
    public void refreshEveryNeedsAtLeastOneTick() {
        Button button = Button.of(Item.of(Material.STONE));

        expectFailure(IllegalArgumentException.class, () -> button.refreshEvery(0));
        expectFailure(IllegalArgumentException.class, () -> button.refreshEvery(-1));
    }

    @Test
    public void aButtonCanRefreshTheWholeMenuAfterItsClick() {
        int[] price = {1};
        Menu menu = Menu.chest(1, "Button", view -> {
            view.item(1, 0, () -> Item.of(Material.PAPER, "&f" + price[0]));
            view.button(0, 0, Item.of(Material.STONE), p -> price[0]++).refreshMenuOnClick();
        });
        toolkit.open(player, menu);

        toolkit.click(player, 0);

        assertEquals("§f2", player.window().name(1));
    }

    @Test
    public void anUnchangedKeySkipsRendering() {
        int[] renders = {0};
        int[] key = {1};
        Menu menu = Menu.chest(1, "Button", view -> view.item(0, 0, () -> {
            renders[0]++;
            return Item.of(Material.STONE, "&f" + key[0]);
        }).renderKey(() -> key[0]));
        MenuView view = toolkit.open(player, menu);

        view.refresh();
        toolkit.scheduler().settle();
        assertEquals(1, renders[0]);

        key[0] = 2;
        view.refresh();
        toolkit.scheduler().settle();
        assertEquals(2, renders[0]);
        assertEquals("§f2", player.window().name(0));
    }

    @Test
    public void aStateInTheKeyStillRedrawsAfterThePaneWasHidden() {
        MutableState<Integer> level = State.of(1);
        Pane[] pane = new Pane[1];
        toolkit.open(player, Menu.chest(1, "Button", view -> {
            pane[0] = view.pane(0, 0, 1, 1);
            pane[0].item(0, 0, () -> Item.of(Material.STONE, "&f" + level.get())).renderKey(level::get);
        }));
        pane[0].visible(false);
        toolkit.scheduler().settle();
        pane[0].visible(true);
        toolkit.scheduler().settle();

        level.set(2);
        toolkit.scheduler().settle();

        assertEquals("§f2", player.window().name(0));
    }
}
