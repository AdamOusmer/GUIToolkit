package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.Material;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * What a menu sends to the client, next to a chest written directly against Bukkit.
 */
public class MenuCostTest extends ServerTest {

    private static final int SLOTS = 54;
    private static final int CHANGING = 22;

    private final MutableState<Integer> amount = State.of(1);
    private final Menu menu = Menu.chest(6, "Shop", view -> {
        view.item(4, 2, () -> Item.of(Material.PAPER, "&aOffer", "&7Today only").amount(amount.get()));
        view.button(0, 0, Item.of(Material.DIAMOND, "&aOffer", "&7Today only"), player -> { });
        view.fill(Item.of(Material.STONE, "&aOffer", "&7Today only"));
    });
    private RealPlayer bob;
    private HandMadeMenu chest;

    @Before
    public void openBoth() {
        bob = server.join("Bob");
        chest = new HandMadeMenu(6, "Shop").listen(server.plugin());
        fill(chest);
    }

    @Test
    public void openingSendsTheSameAsAHandMadeChest() {
        List<String> byHand = sentTo(bob, () -> chest.open(bob.bukkit()));
        List<String> byToolkit = sentTo(alex, () -> menus.open(alex.bukkit(), menu));

        assertEquals(byHand, byToolkit);
        assertEquals(bob.client().takeBytes(), client.takeBytes());
    }

    @Test
    public void aChangedItemSendsTheSameAsSettingItByHand() {
        showBoth();

        List<String> byHand = sentTo(bob, () -> chest.set(CHANGING, HandMadeMenu.stack(Material.PAPER, 2, "&aOffer", "&7Today only")));
        List<String> byToolkit = sentTo(alex, () -> amount.set(2));

        assertEquals(Collections.singletonList("PacketPlayOutSetSlot"), byHand);
        assertEquals(byHand, byToolkit);
        assertEquals(bob.client().takeBytes(), client.takeBytes());
    }

    @Test
    public void redrawingAWholeChestSendsFiftyTimesAsMuchAsTheChangedItem() {
        showBoth();

        sentTo(bob, () -> chest.redraw(MenuCostTest::fill));
        sentTo(alex, () -> amount.set(2));

        int redrawn = bob.client().takeBytes();
        int changed = client.takeBytes();
        assertTrue(redrawn + " and " + changed + " bytes", redrawn > 50 * changed);
    }

    @Test
    public void aCancelledClickSendsTheWholeWindowAsInAnyChest() {
        showBoth();

        List<String> byHand = sentTo(bob, () -> bob.client().click(0, LEFT, ClickMode.SHIFT.ordinal()));
        List<String> byToolkit = sentTo(alex, () -> client.click(0, LEFT, ClickMode.SHIFT.ordinal()));

        assertTrue(byToolkit.toString(), byToolkit.contains("PacketPlayOutWindowItems"));
        assertEquals(byHand, byToolkit);
    }

    private void showBoth() {
        chest.open(bob.bukkit());
        open(menu);
        forget(bob);
        forget(alex);
    }

    private List<String> sentTo(RealPlayer player, Runnable action) {
        forget(player);
        action.run();
        server.ticks(2);
        return player.client().takeReceived();
    }

    private static void forget(RealPlayer player) {
        player.client().takeReceived();
        player.client().takeBytes();
    }

    private static void fill(HandMadeMenu chest) {
        for (int slot = 0; slot < SLOTS; slot++) {
            chest.set(slot, HandMadeMenu.stack(materialAt(slot), 1, "&aOffer", "&7Today only"));
        }
    }

    private static Material materialAt(int slot) {
        if (slot == CHANGING) {
            return Material.PAPER;
        }
        return slot == 0 ? Material.DIAMOND : Material.STONE;
    }
}
