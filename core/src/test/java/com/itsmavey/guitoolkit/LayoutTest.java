package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class LayoutTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void bindPlacesOneElementPerMarkedCellInOrder() {
        Menu menu = Menu.chest(1, "Layout", view -> {
            view.layout("aaaaa    ");
            view.bind('a', index -> Button.of(Item.of(Material.STONE, "&f" + index)));
        });

        toolkit.open(player, menu);

        for (int slot = 0; slot < 5; slot++) {
            assertEquals("§f" + slot, player.window().name(slot));
        }
        for (int slot = 5; slot < 9; slot++) {
            assertEquals(Material.AIR, player.window().material(slot));
        }
    }

    @Test
    public void usingAKeyBeforeLayoutIsCalledFails() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Layout", layout -> { }));

        expectFailure(IllegalStateException.class, () -> view.bind('a', Item.of(Material.STONE)));
    }

    @Test
    public void aSpaceCannotBeUsedAsAKey() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Layout", layout -> layout.layout("a       a")));

        expectFailure(IllegalArgumentException.class, () -> view.bind(' ', Item.of(Material.STONE)));
    }

    @Test
    public void aKeyMissingFromTheLayoutFails() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Layout", layout -> layout.layout("a       a")));

        expectFailure(IllegalArgumentException.class, () -> view.bind('b', Item.of(Material.STONE)));
    }

    @Test
    public void theLayoutMustMatchTheHeightInRows() {
        MenuView view = toolkit.open(player, Menu.chest(2, "Layout", layout -> { }));

        expectFailure(IllegalArgumentException.class, () -> view.layout("aaaaaaaaa"));
    }

    @Test
    public void everyRowMustMatchTheWidthInColumns() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Layout", layout -> { }));

        expectFailure(IllegalArgumentException.class, () -> view.layout("aaa"));
    }

    @Test
    public void twoDifferentKeysBindToDisjointCellsOfTheSameLayout() {
        Menu menu = Menu.chest(1, "Layout", view -> {
            view.layout("aaaaabbbb");
            view.bind('a', Item.of(Material.STONE));
            view.bind('b', Item.of(Material.DIRT));
        });

        toolkit.open(player, menu);

        for (int slot = 0; slot < 5; slot++) {
            assertEquals(Material.STONE, player.window().material(slot));
        }
        for (int slot = 5; slot < 9; slot++) {
            assertEquals(Material.DIRT, player.window().material(slot));
        }
    }
}
