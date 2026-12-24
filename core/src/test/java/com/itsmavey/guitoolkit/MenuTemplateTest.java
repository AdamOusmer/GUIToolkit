package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MenuTemplateTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");
    private final List<String> steps = new ArrayList<>();
    private boolean welcome = true;
    private Consumer<MenuView> rendering = view -> { };

    @Test
    public void everyStepRunsInOrder() {
        Menu menu = new Steps().menu();

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);
        view.refresh();
        toolkit.escape(player);

        assertEquals(Arrays.asList("mayOpen Alex", "render", "clicked 0", "update", "closed Alex"), steps);
    }

    @Test
    public void aRefusedPlayerSeesNothing() {
        welcome = false;

        toolkit.open(player, new Steps().menu());

        assertNull(player.window());
        assertEquals(Collections.singletonList("mayOpen Alex"), steps);
    }

    @Test
    public void renderingCannotCancelTheOpening() {
        rendering = MenuView::cancel;

        toolkit.open(player, new Steps().menu());

        assertNull(player.window());
        assertEquals("It is too late to keep this menu from opening", toolkit.problems().get(0).getThrown().getMessage());
    }

    @Test
    public void theWindowsOwnAccessRuleStillCounts() {
        MenuTemplate closedShop = new MenuTemplate(layout -> Menu.chest(1, "Closed", layout).onlyFor(visitor -> false)) {

            @Override
            protected void render(MenuView view) {
                steps.add("render");
            }
        };

        toolkit.open(player, closedShop.menu());

        assertEquals(Collections.emptyList(), steps);
    }

    @Test
    public void anUpdateMayRefreshAgain() {
        int[] updates = {0};
        MenuTemplate counter = new MenuTemplate(layout -> Menu.chest(1, "Counter", layout)) {

            @Override
            protected void render(MenuView view) {
                view.item(0, 0, () -> Item.of(Material.PAPER, "&f" + updates[0]));
            }

            @Override
            protected void update(MenuView view) {
                updates[0]++;
                view.refresh();
            }
        };

        toolkit.open(player, counter.menu()).refresh();
        toolkit.scheduler().settle();

        assertEquals("§f1", player.window().name(0));
    }

    private final class Steps extends MenuTemplate {

        private Steps() {
            super(layout -> Menu.chest(1, "Steps", layout));
        }

        @Override
        protected boolean mayOpen(Player visitor) {
            steps.add("mayOpen " + visitor.getName());
            return welcome;
        }

        @Override
        protected void render(MenuView view) {
            steps.add("render");
            rendering.accept(view);
        }

        @Override
        protected void update(MenuView view) {
            steps.add("update");
        }

        @Override
        protected void clicked(Click click) {
            steps.add("clicked " + click.slot());
        }

        @Override
        protected void closed(Player leaving) {
            steps.add("closed " + leaving.getName());
        }
    }
}
