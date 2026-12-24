package com.itsmavey.guitoolkit.testing;

import com.itsmavey.guitoolkit.platform.Trade;
import com.itsmavey.guitoolkit.platform.Window;
import com.itsmavey.guitoolkit.platform.WindowInput;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A window kept in memory.
 */
public final class TestWindow implements Window {

    private final TestPlayer viewer;
    private final WindowSpec spec;
    private final WindowInput input;
    private final Map<Integer, ItemStack> slots = new HashMap<>();
    private final Map<Integer, Integer> properties = new HashMap<>();
    private List<Trade> trades = Collections.emptyList();
    private String title;
    private int writes;
    private int resends;
    private boolean refusesToOpen;

    TestWindow(TestPlayer viewer, WindowSpec spec, WindowInput input) {
        this.viewer = viewer;
        this.spec = spec;
        this.input = input;
        this.title = spec.title();
    }

    @Override
    public void open() {
        viewer.close();
        if (!refusesToOpen) {
            viewer.replace(this);
        }
    }

    @Override
    public boolean replace(Window open) {
        boolean fits = spec.hasShapeOf(((TestWindow) open).spec);
        if (fits) {
            viewer.replace(this);
        }
        return fits;
    }

    @Override
    public boolean isOpen() {
        return viewer.window() == this;
    }

    @Override
    public void slot(int slot, ItemStack stack) {
        writes++;
        slots.put(slot, stack);
    }

    @Override
    public void title(String title) {
        this.title = title;
    }

    @Override
    public void property(int id, int value) {
        properties.put(id, value);
    }

    @Override
    public void resend() {
        resends++;
    }

    @Override
    public void trades(List<Trade> trades) {
        this.trades = trades;
    }

    public WindowSpec spec() {
        return spec;
    }

    /**
     * Acts as the client of an anvil, merchant or beacon window.
     */
    public WindowInput input() {
        return input;
    }

    public ItemStack item(int slot) {
        return slots.get(slot);
    }

    public Material material(int slot) {
        ItemStack stack = slots.get(slot);
        return stack == null ? Material.AIR : stack.getType();
    }

    public String name(int slot) {
        ItemStack stack = slots.get(slot);
        return stack == null ? null : stack.getItemMeta().getDisplayName();
    }

    public List<String> lore(int slot) {
        ItemStack stack = slots.get(slot);
        List<String> lore = stack == null ? null : stack.getItemMeta().getLore();
        return lore == null ? Collections.emptyList() : lore;
    }

    public String title() {
        return title;
    }

    public Integer property(int id) {
        return properties.get(id);
    }

    public List<Trade> trades() {
        return trades;
    }

    /**
     * How many times a slot was written since this window was created.
     */
    public int writes() {
        return writes;
    }

    /**
     * How many times the whole window was sent again.
     */
    public int resends() {
        return resends;
    }

    void refuseToOpen() {
        refusesToOpen = true;
    }
}
