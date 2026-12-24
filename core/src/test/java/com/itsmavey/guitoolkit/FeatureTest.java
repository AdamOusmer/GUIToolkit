package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FeatureTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void featuresRunInInstallOrder() {
        List<String> events = new ArrayList<>();
        toolkit.menus().install(recording(events, "one"));
        toolkit.menus().install(recording(events, "two"));

        Menu menu = Menu.chest(1, "Shop", view -> { });
        toolkit.open(player, menu);
        toolkit.escape(player);

        assertEquals(Arrays.asList("one opened", "two opened", "one closed", "two closed"), events);
    }

    @Test
    public void aFeatureSwallowsAClickBeforeAnyHandlerSeesItAndStopsTheRest() {
        boolean[] secondFeatureRan = {false};
        boolean[] buttonClicked = {false};
        toolkit.menus().install(new Feature() {
            @Override
            public boolean clicked(MenuView view, Click click) {
                return false;
            }
        });
        toolkit.menus().install(new Feature() {
            @Override
            public boolean clicked(MenuView view, Click click) {
                secondFeatureRan[0] = true;
                return true;
            }
        });
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), p -> buttonClicked[0] = true));
        toolkit.open(player, menu);

        boolean cancelled = toolkit.click(player, 0);

        assertTrue(cancelled);
        assertFalse(secondFeatureRan[0]);
        assertFalse(buttonClicked[0]);
    }

    @Test(expected = IllegalStateException.class)
    public void installingTheSameFeatureTwiceFails() {
        Feature feature = new Feature() { };
        toolkit.menus().install(feature);
        toolkit.menus().install(feature);
    }

    private static Feature recording(List<String> events, String name) {
        return new Feature() {
            @Override
            public void opened(MenuView view) {
                events.add(name + " opened");
            }

            @Override
            public void closed(MenuView view) {
                events.add(name + " closed");
            }
        };
    }
}
