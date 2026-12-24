package com.itsmavey.guitoolkit.testing;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.item.Skull;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Renders everything item meta can hold; tags are remembered per stack.
 */
public final class TestItems implements ItemRenderer {

    private final Map<ItemStack, Item> rendered = new IdentityHashMap<>();

    @Override
    public ItemStack render(Item item) {
        ItemStack stack = item.base();
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            item.name().ifPresent(meta::setDisplayName);
            if (item.hasLore()) {
                meta.setLore(item.lore());
            }
            item.enchantments().forEach((enchantment, level) -> meta.addEnchant(enchantment, level, true));
            meta.addItemFlags(item.flags().toArray(new ItemFlag[0]));
            meta.spigot().setUnbreakable(item.unbreakable());
            item.editMeta(meta);
            stack.setItemMeta(meta);
        }
        rendered.put(stack, item);
        return stack;
    }

    @Override
    public Optional<Object> tag(ItemStack stack, String key) {
        return Optional.ofNullable(rendered.get(stack)).map(item -> item.tags().get(key));
    }

    @Override
    public Optional<String> texture(ItemStack head) {
        return Optional.ofNullable(rendered.get(head)).flatMap(Item::skull).flatMap(Skull::texture);
    }
}
