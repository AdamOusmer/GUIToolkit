package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Button;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Trade;
import com.itsmavey.guitoolkit.platform.WindowProperty;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Material;

import java.util.Arrays;

final class ContainersTopic {

    private ContainersTopic() {
    }

    static Menu menu() {
        Menu hopper = hopper();
        Menu dispenser = dispenser();
        return Menu.chest(1, "&6Containers", view -> {
            view.button(0, 0, Item.of(Material.HOPPER, "&eHopper"), player -> view.open(hopper));
            view.button(1, 0, Item.of(Material.DROPPER, "&eDispenser"), player -> view.open(dispenser));
            view.button(2, 0, Item.of(Material.FURNACE, "&eFurnace"), player -> view.open(furnace()));
            view.button(3, 0, Item.of(Material.BREWING_STAND_ITEM, "&eBrewing stand"), player -> view.open(brewing()));
            view.button(4, 0, Item.of(Material.ANVIL, "&eAnvil"), player -> view.open(anvil()));
            view.button(5, 0, Item.of(Material.EMERALD, "&eMerchant"), player -> view.open(merchant()));
            view.button(6, 0, Item.of(Material.BEACON, "&eBeacon"), player -> view.open(beacon()));
        });
    }

    private static Menu hopper() {
        Storage storage = Storage.of(5);
        return Menu.hopper("&6Hopper", view -> view.storage(0, 0, 5, 1, storage).placeholder(Item.of(Material.GLASS, " ")));
    }

    private static Menu dispenser() {
        Storage storage = Storage.of(9);
        return Menu.dispenser("&6Dispenser", view -> view.storage(0, 0, 3, 3, storage));
    }

    private static Menu furnace() {
        return Menu.of(WindowType.FURNACE, 1, "&6Furnace", view -> {
            view.place(WindowSlot.FURNACE_INGREDIENT, Button.of(Item.of(Material.COAL, "&7Ingredient")));
            view.place(WindowSlot.FURNACE_FUEL, Button.of(Item.of(Material.COAL, "&7Fuel")));
            view.place(WindowSlot.FURNACE_RESULT, Button.of(Item.of(Material.IRON_INGOT, "&fResult")));

            MutableState<Integer> cookTime = State.of(0);
            view.property(WindowProperty.FURNACE_COOK_TOTAL, State.fixed(200));
            view.property(WindowProperty.FURNACE_COOK_TIME, cookTime);
            view.property(WindowProperty.FURNACE_FUEL_TIME, State.fixed(200));
            view.property(WindowProperty.FURNACE_BURN_TIME, cookTime);
            view.every(5, () -> cookTime.update(time -> (time + 10) % 200));
        });
    }

    private static Menu brewing() {
        return Menu.of(WindowType.BREWING_STAND, 1, "&6Brewing stand", view -> {
            view.place(WindowSlot.BREWING_LEFT_BOTTLE, Button.of(Item.of(Material.GLASS_BOTTLE, "&dBottle")));
            view.place(WindowSlot.BREWING_MIDDLE_BOTTLE, Button.of(Item.of(Material.GLASS_BOTTLE, "&dBottle")));
            view.place(WindowSlot.BREWING_RIGHT_BOTTLE, Button.of(Item.of(Material.GLASS_BOTTLE, "&dBottle")));
            view.place(WindowSlot.BREWING_INGREDIENT, Button.of(Item.of(Material.BLAZE_POWDER, "&6Ingredient")));

            MutableState<Integer> brewTime = State.of(400);
            view.property(WindowProperty.BREWING_TIME, brewTime);
            view.every(5, () -> brewTime.update(time -> time <= 0 ? 400 : time - 20));
        });
    }

    private static Menu anvil() {
        return Menu.of(WindowType.ANVIL, 1, "&6Anvil", view -> {
            view.place(WindowSlot.ANVIL_LEFT, Button.of(Item.of(Material.IRON_INGOT, "&fLeft item")));
            view.place(WindowSlot.ANVIL_RIGHT, Button.of(Item.of(Material.DIAMOND, "&bRight item")));
            view.place(WindowSlot.ANVIL_RESULT, Button.of(Item.of(Material.DIAMOND_SWORD, "&eResult")));
            view.property(WindowProperty.ANVIL_COST, State.fixed(10));
        });
    }

    private static Menu merchant() {
        return Menu.of(WindowType.MERCHANT, 1, "&6Merchant", view -> {
            MutableState<Boolean> bookSoldOut = State.of(false);
            view.follow(bookSoldOut, soldOut -> view.trades(Arrays.asList(
                    Trade.of(Item.of(Material.EMERALD, "&aOne emerald"), Item.of(Material.DIAMOND, "&bA diamond")),
                    Trade.of(Item.of(Material.EMERALD).amount(5), Item.of(Material.BOOK, "&6A free book")).soldOut(soldOut))));
            view.onTradeSelected((player, index) -> {
                if (index == 0) {
                    bookSoldOut.set(true);
                    player.sendMessage("Bought a diamond; the book trade is now sold out.");
                }
            });
        });
    }

    private static Menu beacon() {
        return Menu.of(WindowType.BEACON, 1, "&6Beacon", view -> {
            view.place(WindowSlot.BEACON_PAYMENT, Button.of(Item.of(Material.NETHER_STAR, "&bPayment")));
            view.property(WindowProperty.BEACON_LEVELS, State.fixed(4));
            view.onEffectsChosen((player, primary, secondary) -> player.sendMessage("Chose effects " + primary + " and " + secondary));
        });
    }
}
