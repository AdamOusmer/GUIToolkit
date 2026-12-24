package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Button;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Trade;
import com.itsmavey.guitoolkit.platform.WindowProperty;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WindowsOnTheServerTest extends ServerTest {

    private static final int HOTBAR = 27;

    private final List<String> events = new ArrayList<>();

    @Test
    public void aClickOnAButtonRunsItAndTakesNothing() {
        open(Menu.chest(3, "&6Shop", view ->
                view.button(4, 1, Item.of(Material.DIAMOND, "&bBuy"), player -> events.add(player.getName()))));
        assertEquals("\"§6Shop\"", client.title());
        assertEquals(27, client.size());
        assertEquals("§bBuy", client.slot(13).getItemMeta().getDisplayName());

        click(13, LEFT, ClickMode.CLICK);

        assertEquals(Collections.singletonList("Alex"), events);
        assertNull(client.cursor());
        assertEquals(Material.DIAMOND, client.slot(13).getType());
    }

    @Test
    public void everyWindowShowsItsSlotsAndThePlayersInventoryBelow() {
        alex.bukkit().getInventory().setItem(0, new ItemStack(Material.APPLE));
        alex.bukkit().getInventory().setItem(9, new ItemStack(Material.BREAD));
        assertWindow(WindowType.HOPPER, "minecraft:hopper", 5, 5);
        assertWindow(WindowType.DISPENSER, "minecraft:dispenser", 9, 9);
        assertWindow(WindowType.DROPPER, "minecraft:dispenser", 9, 9);
        assertWindow(WindowType.FURNACE, "minecraft:furnace", 3, 3);
        assertWindow(WindowType.BREWING_STAND, "minecraft:brewing_stand", 4, 4);
        assertWindow(WindowType.WORKBENCH, "minecraft:crafting_table", 0, 10);
        assertWindow(WindowType.ENCHANTING_TABLE, "minecraft:enchanting_table", 0, 2);
        assertWindow(WindowType.ANVIL, "minecraft:anvil", 0, 3);
        assertWindow(WindowType.BEACON, "minecraft:beacon", 1, 1);
        assertWindow(WindowType.MERCHANT, "minecraft:villager", 3, 3);
    }

    @Test
    public void aNewTitleKeepsWhatTheWindowShows() {
        for (WindowType type : Arrays.asList(WindowType.HOPPER, WindowType.FURNACE, WindowType.ENCHANTING_TABLE, WindowType.ANVIL,
                WindowType.BEACON, WindowType.MERCHANT)) {
            open(Menu.of(type, "Old", view -> {
                view.place(0, Button.of(Item.of(Material.DIAMOND)));
                view.after(3, () -> view.title("New"));
            }));
            String before = client.windowType();

            server.ticks(4);

            assertEquals(type.id(), "\"New\"", client.title());
            assertEquals(type.id(), before, client.windowType());
            assertEquals(type.id(), Material.DIAMOND, client.slot(0).getType());
        }
    }

    @Test
    public void furnaceProgressReachesTheClient() {
        open(Menu.of(WindowType.FURNACE, "Furnace", view -> {
            view.property(WindowProperty.FURNACE_COOK_TOTAL, State.fixed(200));
            view.property(WindowProperty.FURNACE_COOK_TIME, State.fixed(50));
            view.after(3, () -> view.title("Hot"));
        }));
        assertEquals(Integer.valueOf(200), client.property(3));
        assertEquals(Integer.valueOf(50), client.property(2));

        server.ticks(4);

        assertEquals("\"Hot\"", client.title());
        assertEquals(Integer.valueOf(50), client.property(2));
    }

    @Test
    public void theAnvilTellsWhatThePlayerTypes() {
        open(Menu.of(WindowType.ANVIL, "Anvil", view -> {
            view.place(WindowSlot.ANVIL_LEFT, Button.of(Item.of(Material.PAPER, "name")));
            view.follow(view.typedText(), events::add);
        }));
        events.clear();

        client.payload("MC|ItemName", data -> FakeClient.write(data, "a", "typed"));
        server.ticks(2);

        assertEquals(Collections.singletonList("typed"), events);
        assertEquals(Material.PAPER, client.slot(0).getType());
    }

    @Test
    public void theBeaconTellsTheChosenEffectsAndKeepsThePayment() {
        open(Menu.of(WindowType.BEACON, "Beacon", view -> {
            view.place(WindowSlot.BEACON_PAYMENT, Button.of(Item.of(Material.EMERALD)));
            view.onEffectsChosen((player, primary, secondary) -> events.add(primary + "," + secondary));
        }));

        client.payload("MC|Beacon", data -> FakeClient.write(data, "writeInt", 1, "writeInt", 10));
        server.ticks(2);

        assertEquals(Collections.singletonList("1,10"), events);
        assertEquals(Material.EMERALD, client.slot(0).getType());
    }

    @Test
    public void theMerchantTellsTheSelectedTrade() {
        open(Menu.of(WindowType.MERCHANT, "Merchant", view -> {
            view.trades(Collections.singletonList(Trade.of(Item.of(Material.EMERALD), Item.of(Material.DIAMOND))));
            view.onTradeSelected((player, index) -> events.add("trade " + index));
        }));
        assertTrue(client.takeReceived().contains("PacketPlayOutCustomPayload"));

        client.payload("MC|TrSel", data -> FakeClient.write(data, "writeInt", 0));
        server.ticks(2);

        assertEquals(Collections.singletonList("trade 0"), events);
    }

    @Test
    public void aCoveredInventoryComesBackAfterClosing() {
        alex.bukkit().getInventory().setItem(0, new ItemStack(Material.APPLE));
        open(Menu.chest(3, "Canvas", view -> view.playerInventory().button(0, 3, Item.of(Material.WOOL), player -> events.add("wool")))
                .coverPlayerInventory());
        assertEquals(Material.WOOL, client.slot(27 + HOTBAR).getType());

        click(27 + HOTBAR, LEFT, ClickMode.CLICK);
        assertEquals(Collections.singletonList("wool"), events);
        assertEquals(Material.APPLE, alex.bukkit().getInventory().getItem(0).getType());

        client.closeWindow();
        server.ticks(2);
        assertEquals(Material.APPLE, client.slot(36).getType());
    }

    @Test
    public void closingShowsTheRealInventory() {
        alex.bukkit().getInventory().setItem(0, new ItemStack(Material.APPLE));
        open(Menu.chest(3, "Menu", view -> { }));
        assertNull(client.slot(36));

        client.closeWindow();

        assertEquals(Material.APPLE, client.slot(36).getType());
    }

    @Test
    public void closingTellsTheMenuOnce() {
        open(Menu.chest(1, "Menu", view -> view.onClose(player -> events.add("closed"))));

        client.closeWindow();
        server.ticks(2);

        assertEquals(Collections.singletonList("closed"), events);
        assertTrue(!menus.viewOf(alex.bukkit()).isPresent());
    }

    @Test
    public void aMenuThatRefusesToCloseComesBack() {
        open(Menu.chest(1, "Stay", view -> view.closeable(false)));

        client.closeWindow();
        server.ticks(3);

        assertEquals("\"Stay\"", client.title());
        assertEquals("minecraft:container", client.windowType());
    }

    private void assertWindow(WindowType type, String clientName, int announcedSlots, int slots) {
        open(Menu.of(type, "Window", view -> view.fill(Item.of(Material.DIAMOND))));

        assertEquals(clientName, client.windowType());
        assertEquals(clientName, announcedSlots, client.size());
        for (int slot = 0; slot < slots; slot++) {
            assertEquals(clientName, Material.DIAMOND, client.slot(slot).getType());
        }
        assertEquals(clientName, Material.BREAD, client.slot(slots).getType());
        assertEquals(clientName, Material.APPLE, client.slot(slots + HOTBAR).getType());

        server.ticks(3);
        assertEquals(clientName, client.windowType());
    }

    @Test
    public void aChangeOfOnlyTheNameIsSentAtOnce() {
        MutableState<Integer> seconds = State.of(3);
        open(Menu.of(WindowType.WORKBENCH, "Countdown", view -> {
            view.place(WindowSlot.WORKBENCH_RESULT, Button.of(() -> Item.of(Material.WATCH, "&f" + seconds.get())));
            view.place(0, Button.of(() -> Item.of(Material.WATCH, "&f" + seconds.get())));
        }));
        server.ticks(3);
        client.takeReceived();

        seconds.set(2);
        menus.viewOf(alex.bukkit()).get().flush();

        assertEquals("§f2", client.slot(0).getItemMeta().getDisplayName());
        assertEquals("§f2", client.slot(1).getItemMeta().getDisplayName());
        server.ticks(25);
        assertEquals(Collections.nCopies(3, "PacketPlayOutSetSlot"), client.takeReceived());
    }

    @Test
    public void aMenuOfTheSameShapeTakesOverTheOpenWindow() {
        Menu child = Menu.chest(1, "Child", view -> {
            view.item(1, 0, Item.of(Material.DIRT));
            view.back(8, 0);
        });
        open(Menu.chest(1, "Parent", view -> {
            view.item(0, 0, Item.of(Material.STONE));
            view.button(8, 0, Item.of(Material.ARROW), player -> view.open(child));
        }));
        Inventory window = alex.bukkit().getOpenInventory().getTopInventory();
        alex.bukkit().setItemOnCursor(new ItemStack(Material.APPLE, 2));

        click(8, LEFT, ClickMode.CLICK);

        assertEquals("\"Child\"", client.title());
        assertEquals(window, alex.bukkit().getOpenInventory().getTopInventory());
        assertNull(client.slot(0));
        assertEquals(Material.DIRT, client.slot(1).getType());
        assertEquals(2, alex.bukkit().getItemOnCursor().getAmount());

        click(8, LEFT, ClickMode.CLICK);

        assertEquals("\"Parent\"", client.title());
        assertEquals(window, alex.bukkit().getOpenInventory().getTopInventory());
        assertEquals(Material.STONE, client.slot(0).getType());
        assertNull(client.slot(1));
    }

    @Test
    public void aClickMadeBeforeThePlayerSawTheNextMenuIsIgnored() {
        Menu next = Menu.chest(1, "Next", view -> view.button(0, 0, Item.of(Material.TNT), player -> events.add("too soon")));
        open(Menu.chest(1, "First", view -> view.button(0, 0, Item.of(Material.STONE), player -> view.open(next))));
        client.clickLate(0, () -> click(0, LEFT, ClickMode.CLICK));
        server.ticks(2);

        assertEquals("\"Next\"", client.title());
        assertEquals(Collections.emptyList(), events);

        click(0, LEFT, ClickMode.CLICK);
        assertEquals(Collections.singletonList("too soon"), events);
    }

    @Test
    public void aCoveredInventoryStaysCoveredInTheNextMenu() {
        alex.bukkit().getInventory().setItem(9, new ItemStack(Material.BREAD));
        Menu next = Menu.chest(1, "Next", view -> view.item(0, 1, Item.of(Material.DIRT))).coverPlayerInventory();
        open(Menu.chest(1, "First", view ->
                view.button(0, 1, Item.of(Material.STONE), player -> view.open(next))).coverPlayerInventory());

        click(9, LEFT, ClickMode.CLICK);
        assertEquals(Material.DIRT, client.slot(9).getType());

        alex.bukkit().closeInventory();
        server.ticks(2);
        assertEquals(Material.BREAD, alex.bukkit().getInventory().getItem(9).getType());
    }

    @Test
    public void moreRowsOpenALargerWindowForTheSameMenu() {
        open(Menu.chest(1, "Bag", view -> {
            view.button(0, 0, Item.of(Material.CHEST), player -> view.rows(3));
            view.onOpen(player -> events.add("opened"));
            view.onClose(player -> events.add("closed"));
        }));

        click(0, LEFT, ClickMode.CLICK);

        assertEquals(27, client.size());
        assertEquals(Collections.singletonList("opened"), events);
    }

    @Test
    public void everyWayOfClickingArrivesAsWhatItIs() {
        open(Menu.chest(1, "Clicks", view -> {
            view.item(0, 0, Item.of(Material.STONE));
            view.onClick((player, click) -> events.add(click.type() + " " + click.action() + " " + click.hotbarButton()));
        }));

        click(0, LEFT, ClickMode.CLICK);
        click(0, RIGHT, ClickMode.CLICK);
        click(0, LEFT, ClickMode.SHIFT);
        click(0, RIGHT, ClickMode.SHIFT);
        click(0, 4, ClickMode.NUMBER_KEY);
        click(0, LEFT, ClickMode.DROP);
        click(0, RIGHT, ClickMode.DROP);

        assertEquals(Arrays.asList("LEFT PICKUP_ALL -1", "RIGHT PICKUP_HALF -1", "SHIFT_LEFT MOVE_TO_OTHER_INVENTORY -1",
                "SHIFT_RIGHT MOVE_TO_OTHER_INVENTORY -1", "NUMBER_KEY HOTBAR_SWAP 4", "DROP DROP_ONE_SLOT -1",
                "CONTROL_DROP DROP_ALL_SLOT -1"), events);
    }

    @Test
    public void teleportingClosesTheMenuFirst() {
        open(Menu.chest(1, "Warps", view -> {
            view.button(0, 0, Item.of(Material.COMPASS), player -> {
                player.teleport(new Location(player.getWorld(), 1, 70, 1));
                events.add("teleported");
            });
            view.onClose(player -> events.add("closed"));
        }));

        click(0, LEFT, ClickMode.CLICK);

        assertEquals(Arrays.asList("closed", "teleported"), events);
        assertNull(client.windowType());
    }

    @Test
    public void whatTheClientWorksOutItselfIsCorrected() {
        for (WindowType type : Arrays.asList(WindowType.WORKBENCH, WindowType.ANVIL, WindowType.MERCHANT)) {
            for (int clicked = 0; clicked < type.size(type.maxRows()); clicked++) {
                open(Menu.of(type, "Window", view -> view.fill(Item.of(Material.DIAMOND))));

                click(clicked, RIGHT, ClickMode.CLICK);

                for (int slot = 0; slot < type.size(type.maxRows()); slot++) {
                    assertEquals(type + " slot " + slot, Material.DIAMOND, client.slot(slot).getType());
                }
            }
        }
    }

    @Test
    public void typingKeepsTheResultAndTheCost() {
        open(Menu.of(WindowType.ANVIL, "Anvil", view -> {
            view.place(WindowSlot.ANVIL_RESULT, Button.of(Item.of(Material.DIAMOND)));
            view.property(WindowProperty.ANVIL_COST, State.fixed(10));
        }));

        for (String typed : Arrays.asList("name", "name", "")) {
            client.rename(typed);

            assertEquals(Material.DIAMOND, client.slot(2).getType());
            assertEquals(Integer.valueOf(10), client.property(0));
        }
    }

    @Test
    public void anUnchangedSlotIsNotSentAgain() {
        open(Menu.chest(1, "Idle", view -> {
            view.place(0, Button.of(() -> Item.of(Material.WATCH, "&fsame")));
            view.refreshEvery(1);
        }));
        client.takeReceived();

        server.ticks(25);

        assertEquals(Collections.emptyList(), client.takeReceived());
    }

    @Test
    public void theNextMenuTakesClicksAfterTheServerRefusedOne() {
        alex.bukkit().getInventory().setItem(9, new ItemStack(Material.BREAD));
        Menu next = Menu.chest(1, "Next", view -> view.button(0, 0, Item.of(Material.STONE), player -> events.add("clicked")));
        open(Menu.chest(1, "First", view -> {
            view.unlockPlayerInventory();
            view.after(4, () -> view.open(next));
        }));
        client.clickUnaware(9);
        server.ticks(5);
        assertEquals("\"Next\"", client.title());

        click(0, LEFT, ClickMode.CLICK);

        assertEquals(Collections.singletonList("clicked"), events);
    }

    @Test
    public void aTitleStillOnItsWayDoesNotBringAClosedMenuBack() throws InterruptedException {
        open(Menu.chest(1, "Old", view -> view.after(3, () -> view.title("New"))));
        server.ticks(4);
        client.takeReceived();
        client.closeWindow();
        assertTrue(client.takeReceived().contains("PacketPlayOutCloseWindow"));

        open(Menu.chest(1, "Old", view -> { }));
        Thread.sleep(300);
        client.takeReceived();
        client.closeWindow();
        assertFalse(client.takeReceived().contains("PacketPlayOutCloseWindow"));
    }
}
