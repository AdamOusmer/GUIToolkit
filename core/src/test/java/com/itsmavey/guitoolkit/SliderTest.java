package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SliderTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");
    private final Item filled = Item.of(Material.DIAMOND);
    private final Item empty = Item.of(Material.COAL);

    @Test
    public void startsAtZeroWithEveryCellEmpty() {
        Slider slider = Slider.horizontal(4, filled, empty);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);

        assertEquals(0.0, slider.value(), 0.0);
        for (int slot = 0; slot < 4; slot++) {
            assertEquals(Material.COAL, player.window().material(slot));
        }
    }

    @Test
    public void clickingACellSetsTheValueToThatFraction() {
        Slider slider = Slider.horizontal(4, filled, empty);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        toolkit.click(player, 2);

        assertEquals(0.75, slider.value(), 0.0001);
        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.DIAMOND, player.window().material(1));
        assertEquals(Material.DIAMOND, player.window().material(2));
        assertEquals(Material.COAL, player.window().material(3));
    }

    @Test
    public void clickingTheOnlyFilledFirstCellEmptiesIt() {
        Slider slider = Slider.horizontal(4, filled, empty);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        assertEquals(0.25, slider.value(), 0.0001);

        toolkit.click(player, 0);
        assertEquals(0.0, slider.value(), 0.0001);
        assertEquals(Material.COAL, player.window().material(0));
    }

    @Test
    public void clickingTheOnlyFilledCellEmptiesItWhateverValueFilledIt() {
        MutableState<Double> volume = State.of(0.2);
        Slider slider = Slider.horizontal(4, filled, empty).bind(volume);

        toolkit.open(player, Menu.chest(1, "Slider", view -> view.place(0, 0, slider)));
        assertEquals(Material.DIAMOND, player.window().material(0));
        toolkit.click(player, 0);

        assertEquals(0.0, slider.value(), 0.0);
        assertEquals(Material.COAL, player.window().material(0));
    }

    @Test
    public void clickingTheFirstCellWhileSeveralAreFilledSetsItToTheFirstFraction() {
        Slider slider = Slider.horizontal(4, filled, empty);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        toolkit.click(player, 2);
        assertEquals(0.75, slider.value(), 0.0001);

        toolkit.click(player, 0);
        assertEquals(0.25, slider.value(), 0.0001);
    }

    @Test
    public void verticalSliderFillsFromTheBottomUp() {
        Slider slider = Slider.vertical(3, filled, empty);
        Menu menu = Menu.chest(3, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        toolkit.click(player, 9);

        assertEquals(2.0 / 3.0, slider.value(), 0.0001);
        assertEquals(Material.COAL, player.window().material(0));
        assertEquals(Material.DIAMOND, player.window().material(9));
        assertEquals(Material.DIAMOND, player.window().material(18));
    }

    @Test
    public void onChangeReceivesTheNewValue() {
        double[] changed = {-1};
        Slider slider = Slider.horizontal(2, filled, empty).onChange((clicker, value) -> changed[0] = value);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        toolkit.click(player, 1);

        assertEquals(1.0, changed[0], 0.0001);
    }

    @Test
    public void bindUsesAnExternalSharedState() {
        MutableState<Double> shared = State.of(0.0);
        Slider slider = Slider.horizontal(2, filled, empty).bind(shared);
        Menu menu = Menu.chest(1, "Slider", view -> view.place(0, 0, slider));

        toolkit.open(player, menu);
        shared.set(1.0);
        toolkit.scheduler().settle();

        assertEquals(Material.DIAMOND, player.window().material(0));
        assertEquals(Material.DIAMOND, player.window().material(1));
    }

    @Test
    public void valueClampsOutOfRangeInput() {
        Slider slider = Slider.horizontal(4, filled, empty);

        slider.value(5.0);
        assertEquals(1.0, slider.value(), 0.0001);

        slider.value(-5.0);
        assertEquals(0.0, slider.value(), 0.0001);
    }
}
