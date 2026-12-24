package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.Material;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public class OwnerTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    private final WarpMenus owner = new WarpMenus();

    @Before
    public void declareAMenuWithAListFromCode() {
        folder.extensions.owner(owner);
        folder.with("menus/warps.yml", "title: Warps", "field: menu", "layout: ['#wwwwwww#', '         ']", "items:",
                "  '#': { material: GLASS }",
                "  w: { content: 'method: fill' }");
    }

    @Test
    public void aLoadedMenuIsKeptInItsFieldAndFilledByItsMethod() {
        folder.load();
        TestPlayer player = folder.toolkit.player("Alex");

        folder.toolkit.open(player, owner.menu);
        assertEquals(Material.GLASS, player.window().material(0));
        assertEquals("§fspawn", player.window().name(1));

        folder.toolkit.click(player, 17);
        assertEquals("§f8", player.window().name(1));
        folder.toolkit.click(player, 1);
        assertEquals(Arrays.asList("Alex to 8"), owner.visits);
    }

    @Test
    public void reloadingReplacesTheMenuUnlessTheFileIsWrong() {
        ConfiguredMenus configured = folder.load();
        Menu first = owner.menu;

        configured.reload();
        Menu second = owner.menu;
        assertNotSame(first, second);

        folder.with("menus/broken.yml", "title: Broken");
        try {
            configured.reload();
            fail("expected a mistake");
        } catch (MenuConfigException expected) {
            assertSame(second, owner.menu);
        }
    }

    @Test
    public void twoMenusCannotBeKeptInTheSameField() {
        folder.with("menus/copy.yml", "title: Copy", "type: hopper", "field: menu", "layout: ['     ']");
        try {
            folder.load();
            fail("expected a mistake");
        } catch (MenuConfigException e) {
            assertEquals("menus/warps.yml: field: another menu is already kept in menu", e.getMessage());
        }
    }

    @Test
    public void contentCanAlsoBeRegisteredAndUsedInAPattern() {
        folder.extensions.contents().register("repeat", settings -> {
            Item item = Item.of(settings.constant("value", Material.class));
            return (context, view, key) -> view.bind(key, item);
        });
        folder.with("patterns/frame.yml", "layout: ['x   x']", "items: { x: { content: 'repeat: STONE' } }");
        folder.with("menus/framed.yml", "title: Framed", "type: hopper", "pattern: frame");
        TestPlayer player = folder.toolkit.player("Alex");

        folder.load().open(player.handle(), "framed");
        folder.toolkit.scheduler().settle();

        assertEquals(Material.STONE, player.window().material(4));
    }

    private abstract static class Warps {

        final List<String> visits = new ArrayList<>();
        Menu menu;

        private void fill(MenuContext context, MenuView view, char key) {
            List<String> warps = Arrays.asList("spawn", "2", "3", "4", "5", "6", "7", "8");
            view.pages(key, warps, warp -> Item.of(Material.PAPER, "&f" + warp),
                    (player, warp) -> visits.add(context.player().getName() + " to " + warp)).toolbar(1);
        }
    }

    private static final class WarpMenus extends Warps {
    }
}
