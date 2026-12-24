package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import com.itsmavey.guitoolkit.platform.SkinSource;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Turns items into stacks once each. The returned stacks are shared, so they must not be changed.
 */
final class Painter {

    private final ItemRenderer renderer;
    private final SkinSource skins;
    private final Map<Item, ItemStack> painted = new WeakHashMap<>();

    Painter(ItemRenderer renderer, SkinSource skins) {
        this.renderer = renderer;
        this.skins = skins;
    }

    ItemStack paint(Item item) {
        Optional<String> owner = item.skull().flatMap(Skull::owner);
        if (!owner.isPresent()) {
            return painted.computeIfAbsent(item, renderer::render);
        }
        String texture = skins.textureOf(owner.get()).get();
        return texture == null
                ? renderer.render(item)
                : painted.computeIfAbsent(item, head -> renderer.render(head.skull(Skull.texture(texture))));
    }
}
