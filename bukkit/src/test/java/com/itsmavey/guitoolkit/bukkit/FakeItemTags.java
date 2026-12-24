package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Remembers what was asked of it instead of touching real NBT, so {@link BukkitItems} can be tested without a server.
 */
final class FakeItemTags implements ItemTags {

    private final Map<ItemStack, String> merged = new HashMap<>();
    private final Map<ItemStack, Map<String, Object>> written = new HashMap<>();
    private final Map<ItemStack, String> textured = new HashMap<>();
    private final Map<ItemStack, Boolean> glowing = new HashMap<>();

    @Override
    public boolean isItem(Material material) {
        return material != Material.REDSTONE_TORCH_OFF;
    }

    @Override
    public ItemStack merge(ItemStack stack, String mojangson) {
        merged.put(stack, mojangson);
        return stack;
    }

    @Override
    public ItemStack write(ItemStack stack, Map<String, Object> tags) {
        written.put(stack, new HashMap<>(tags));
        return stack;
    }

    @Override
    public Optional<Object> read(ItemStack stack, String key) {
        Map<String, Object> tags = written.get(stack);
        return tags == null ? Optional.empty() : Optional.ofNullable(tags.get(key));
    }

    @Override
    public ItemStack glow(ItemStack stack) {
        glowing.put(stack, true);
        return stack;
    }

    @Override
    public ItemStack texture(ItemStack head, String base64) {
        textured.put(head, base64);
        return head;
    }

    @Override
    public Optional<String> texture(ItemStack head) {
        return Optional.ofNullable(textured.get(head));
    }

    String mergedNbt(ItemStack stack) {
        return merged.get(stack);
    }

    boolean wasGlowed(ItemStack stack) {
        return glowing.getOrDefault(stack, false);
    }
}
