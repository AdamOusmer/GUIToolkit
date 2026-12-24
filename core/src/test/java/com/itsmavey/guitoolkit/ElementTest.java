package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ElementTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void aNewWidgetOnlyExtendsElement() {
        toolkit.open(player, Menu.chest(1, "Lamp", view -> view.place(0, 0, new Dimmer())));
        assertEquals(1, player.window().item(0).getAmount());

        toolkit.click(player, 0, ClickType.LEFT);
        toolkit.click(player, 0, ClickType.LEFT);
        toolkit.click(player, 0, ClickType.DROP);

        assertEquals(2, player.window().item(0).getAmount());
    }

    private static final class Dimmer extends Element {

        private final MutableState<Integer> level = State.of(1);

        private Dimmer() {
            allow(ClickType.DROP);
        }

        @Override
        protected Item render() {
            return Item.of(Material.TORCH).amount(level.get());
        }

        @Override
        protected void click(Player player, Click click) {
            level.update(current -> click.type() == ClickType.DROP ? current - 1 : current + 1);
        }
    }
}
