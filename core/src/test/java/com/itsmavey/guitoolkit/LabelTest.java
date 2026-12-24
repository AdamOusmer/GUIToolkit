package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LabelTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    private static Item letter(Character character) {
        return character == ' ' ? null : Item.of(Material.PAPER, String.valueOf(character));
    }

    @Test
    public void rendersEachCharacterThroughTheFont() {
        Menu menu = Menu.chest(1, "Label", view -> view.place(0, 0, Label.of("Hi", LabelTest::letter)));

        toolkit.open(player, menu);

        assertEquals("§fH", player.window().name(0));
        assertEquals("§fi", player.window().name(1));
    }

    @Test
    public void positionsBeyondTheTextLengthAreEmpty() {
        Menu menu = Menu.chest(1, "Label", view -> view.place(0, 0, Label.of(5, State.fixed("Hi"), LabelTest::letter)));

        toolkit.open(player, menu);

        assertEquals("§fH", player.window().name(0));
        assertEquals("§fi", player.window().name(1));
        for (int slot = 2; slot < 5; slot++) {
            assertEquals(Material.AIR, player.window().material(slot));
        }
    }

    @Test
    public void theFontMayReturnNullForASpecificCharacter() {
        Menu menu = Menu.chest(1, "Label", view -> view.place(0, 0, Label.of("A B", LabelTest::letter)));

        toolkit.open(player, menu);

        assertEquals("§fA", player.window().name(0));
        assertEquals(Material.AIR, player.window().material(1));
        assertEquals("§fB", player.window().name(2));
    }

    @Test
    public void aDynamicTextRedrawsWhenTheStateChanges() {
        MutableState<String> text = State.of("Hi");
        Menu menu = Menu.chest(1, "Label", view -> view.place(0, 0, Label.of(4, text, LabelTest::letter)));

        toolkit.open(player, menu);
        text.set("Bye!");
        toolkit.scheduler().settle();

        assertEquals("§fB", player.window().name(0));
        assertEquals("§fy", player.window().name(1));
        assertEquals("§fe", player.window().name(2));
        assertEquals("§f!", player.window().name(3));
    }

    @Test
    public void ofWithoutALengthUsesTheLengthOfTheGivenText() {
        Label label = Label.of("Hello", LabelTest::letter);

        assertEquals(5, label.width());
        assertEquals(1, label.height());
    }
}
