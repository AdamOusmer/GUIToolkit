package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RefTest {

    private static final Ref<Toggle> LIGHT = Ref.named("light");

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void otherCodeFindsEveryElementWithTheName() {
        MenuView view = toolkit.open(player, Menu.chest(1, "House", layout -> {
            layout.layout("lll      ");
            layout.bind('l', index -> layout.assign(LIGHT, Toggle.of(Item.of(Material.TORCH), Item.of(Material.COAL))));
        }));

        List<Toggle> lights = view.elements(LIGHT);
        view.element(LIGHT).value(true);
        toolkit.scheduler().settle();

        assertEquals(3, lights.size());
        assertEquals(Material.COAL, player.window().material(0));
        assertEquals(Material.TORCH, player.window().material(2));
    }

    @Test
    public void aNameWithoutAnElementIsAMistake() {
        MenuView view = toolkit.open(player, Menu.chest(1, "House", layout -> { }));

        assertTrue(view.elements(LIGHT).isEmpty());
        assertEquals("Nothing in menu \"House\" of Alex was assigned to light",
                expectFailure(NoSuchElementException.class, () -> view.element(LIGHT)).getMessage());
    }
}
