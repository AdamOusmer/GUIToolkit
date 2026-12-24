package com.itsmavey.guitoolkit.storage;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class Stacks {

    private Stacks() {
    }

    public static ItemStack orNull(ItemStack stack) {
        return stack == null || stack.getType() == Material.AIR || stack.getAmount() < 1 ? null : stack;
    }

    public static ItemStack copy(ItemStack stack) {
        ItemStack present = orNull(stack);
        return present == null ? null : present.clone();
    }

    public static ItemStack ofAmount(ItemStack stack, int amount) {
        if (stack == null || amount < 1) {
            return null;
        }
        ItemStack copy = stack.clone();
        copy.setAmount(amount);
        return copy;
    }

    public static boolean same(ItemStack first, ItemStack second) {
        return first == null || second == null ? first == second : first.equals(second);
    }
}
