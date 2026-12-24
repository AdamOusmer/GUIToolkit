package com.itsmavey.guitoolkit.platform;

import com.itsmavey.guitoolkit.item.Item;

import java.util.Objects;
import java.util.Optional;

public final class Trade {

    private final Item firstCost;
    private final Item secondCost;
    private final Item result;
    private final boolean soldOut;

    private Trade(Item firstCost, Item secondCost, Item result, boolean soldOut) {
        this.firstCost = Objects.requireNonNull(firstCost, "firstCost");
        this.secondCost = secondCost;
        this.result = Objects.requireNonNull(result, "result");
        this.soldOut = soldOut;
    }

    public static Trade of(Item cost, Item result) {
        return new Trade(cost, null, result, false);
    }

    public static Trade of(Item firstCost, Item secondCost, Item result) {
        return new Trade(firstCost, Objects.requireNonNull(secondCost, "secondCost"), result, false);
    }

    public Trade soldOut(boolean soldOut) {
        return new Trade(firstCost, secondCost, result, soldOut);
    }

    public Item firstCost() {
        return firstCost;
    }

    public Optional<Item> secondCost() {
        return Optional.ofNullable(secondCost);
    }

    public Item result() {
        return result;
    }

    public boolean isSoldOut() {
        return soldOut;
    }
}
