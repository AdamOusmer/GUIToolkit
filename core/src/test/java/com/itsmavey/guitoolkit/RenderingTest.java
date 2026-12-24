package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.state.AsyncState;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RenderingTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void changingOneStateWritesOnlyItsOwnSlot() {
        MutableState<Integer> stateA = State.of(1);
        MutableState<Integer> stateB = State.of(1);
        Menu menu = Menu.chest(1, "Rendering", view -> {
            view.item(0, 0, () -> Item.of(Material.STONE, "&f" + stateA.get()));
            view.item(1, 0, () -> Item.of(Material.STONE, "&f" + stateB.get()));
        });

        toolkit.open(player, menu);
        int writesAfterOpen = player.window().writes();

        stateA.set(2);
        toolkit.scheduler().settle();

        assertEquals(writesAfterOpen + 1, player.window().writes());
        assertEquals("§f2", player.window().name(0));
        assertEquals("§f1", player.window().name(1));
    }

    @Test
    public void refreshingWithoutAChangeWritesNothingForConstantItems() {
        Menu menu = Menu.chest(1, "Rendering", view -> view.item(0, 0, Item.of(Material.STONE)));

        toolkit.open(player, menu);
        int writesAfterOpen = player.window().writes();

        MenuView view = toolkit.view(player);
        view.refresh();
        toolkit.scheduler().settle();

        assertEquals(writesAfterOpen, player.window().writes());
    }

    @Test
    public void aChangeFromAnotherThreadStillUpdatesTheWindow() throws InterruptedException {
        MutableState<Integer> value = State.of(1);
        Menu menu = Menu.chest(1, "Rendering", view -> view.item(0, 0, () -> Item.of(Material.STONE, "&f" + value.get())));

        toolkit.open(player, menu);

        Thread writer = new Thread(() -> value.set(2));
        writer.start();
        writer.join();
        toolkit.scheduler().settle();

        assertEquals("§f2", player.window().name(0));
    }

    @Test
    public void aRenderThatThrowsIsLoggedOnceAndLeavesOtherSlotsAlone() {
        MutableState<Integer> other = State.of(1);
        Menu menu = Menu.chest(1, "Rendering", view -> {
            view.place(0, 0, new Element() {

                @Override
                protected Item render() {
                    throw new RuntimeException("boom");
                }
            });
            view.item(1, 0, () -> Item.of(Material.STONE, "&f" + other.get()));
        });

        toolkit.open(player, menu);
        assertEquals(1, toolkit.problems().size());
        assertEquals(Material.AIR, player.window().material(0));
        assertEquals("§f1", player.window().name(1));

        MenuView view = toolkit.view(player);
        view.refresh();
        toolkit.scheduler().settle();
        other.set(2);
        toolkit.scheduler().settle();

        assertEquals(1, toolkit.problems().size());
        assertEquals("§f2", player.window().name(1));
    }

    @Test
    public void anElementThatStopsBeingVisibleStopsRenderingUntilShownAgain() {
        MutableState<Integer> value = State.of(1);
        int[] renders = {0};
        Pane[] child = new Pane[1];
        Menu menu = Menu.chest(1, "Rendering", view -> {
            child[0] = view.pane(0, 0, 1, 1);
            child[0].place(0, 0, new Element() {

                @Override
                protected Item render() {
                    renders[0]++;
                    return Item.of(Material.STONE, "&f" + value.get());
                }
            });
        });

        toolkit.open(player, menu);
        assertEquals(1, renders[0]);
        assertEquals("§f1", player.window().name(0));

        child[0].visible(false);
        toolkit.scheduler().settle();
        int rendersWhileHidden = renders[0];

        value.set(2);
        toolkit.scheduler().settle();
        value.set(3);
        toolkit.scheduler().settle();

        assertEquals(rendersWhileHidden, renders[0]);
        assertEquals(Material.AIR, player.window().material(0));

        child[0].visible(true);
        toolkit.scheduler().settle();

        assertEquals(rendersWhileHidden + 1, renders[0]);
        assertEquals("§f3", player.window().name(0));
    }

    @Test
    public void aFailedLoadIsLoggedAndKeepsThePlaceholder() {
        toolkit.open(player, Menu.chest(1, "Rendering", view -> {
            AsyncState<String> balance = view.load("&7Loading", () -> {
                throw new IllegalStateException("no database");
            });
            view.item(0, 0, () -> Item.of(Material.STONE, balance.get()));
        }));
        assertTrue(toolkit.problems().isEmpty());

        toolkit.scheduler().finishAsync();

        assertEquals(1, toolkit.problems().size());
        assertEquals("§7Loading", player.window().name(0));
    }

    @Test
    public void aHeadIsDrawnAgainOnceItsSkinIsKnown() {
        String texture = Skull.url("http://textures.minecraft.net/texture/abc123").texture().orElseThrow(AssertionError::new);
        Menu menu = Menu.chest(1, "Rendering", view -> {
            view.item(0, 0, Item.head(Skull.player("Steve"), "&fSteve"));
            view.item(1, 0, Item.of(Material.STONE));
        });
        toolkit.open(player, menu);
        int writesAfterOpen = player.window().writes();

        toolkit.skin("Steve").set(texture);
        toolkit.scheduler().settle();

        assertEquals(writesAfterOpen + 1, player.window().writes());
        assertEquals(Optional.of(texture), toolkit.menus().texture(player.window().item(0)));
    }
}
