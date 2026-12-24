package com.itsmavey.guitoolkit.testing;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Item meta kept as named properties: {@code setX}, {@code getX} and {@code hasX} read and write the property X, and
 * {@code addX} appends to the list X.
 */
final class TestMeta implements InvocationHandler {

    private final Class<? extends ItemMeta> type;
    private final Map<String, Object> properties;

    private TestMeta(Class<? extends ItemMeta> type, Map<String, Object> properties) {
        this.type = type;
        this.properties = properties;
    }

    static ItemMeta of(Material material) {
        return material == Material.AIR ? null : new TestMeta(typeOf(material), new HashMap<>()).proxy();
    }

    static boolean same(ItemMeta first, ItemMeta second) {
        return propertiesOf(first).equals(propertiesOf(second));
    }

    static ItemMeta convert(ItemMeta meta, Material material) {
        return new TestMeta(typeOf(material), copy(propertiesOf(meta))).proxy();
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) {
        String name = method.getName();
        switch (name) {
            case "equals":
                return arguments[0] instanceof ItemMeta && same((ItemMeta) proxy, (ItemMeta) arguments[0]);
            case "hashCode":
                return properties.hashCode();
            case "toString":
                return type.getSimpleName() + properties;
            case "clone":
                return new TestMeta(type, copy(properties)).proxy();
            case "spigot":
                return new Unbreakable();
            case "addEnchant":
                return put(map("Enchants"), arguments);
            case "addStoredEnchant":
                return put(map("StoredEnchants"), arguments);
            case "getEnchantLevel":
                return map("Enchants").getOrDefault(arguments[0], 0);
            case "hasEnchant":
                return map("Enchants").containsKey(arguments[0]);
            case "removeEnchant":
                return map("Enchants").remove(arguments[0]) != null;
            case "getEnchants":
            case "getStoredEnchants":
                return new LinkedHashMap<>(map(name.substring(3)));
            case "addItemFlags":
                return flags().addAll(Arrays.asList((ItemFlag[]) arguments[0]));
            case "removeItemFlags":
                return flags().removeAll(Arrays.asList((ItemFlag[]) arguments[0]));
            case "hasItemFlag":
                return flags().contains(arguments[0]);
            case "getItemFlags":
                return new LinkedHashSet<>(flags());
            default:
                return property(method, arguments);
        }
    }

    private Object property(Method method, Object[] arguments) {
        String name = method.getName();
        if (name.startsWith("set")) {
            Object value = arguments[arguments.length - 1];
            properties.put(name.substring(3), value instanceof Object[] ? asList(value) : value instanceof List ? asList(value) : value);
            properties.values().removeIf(stored -> stored == null);
            return method.getReturnType() == boolean.class ? true : null;
        }
        if (name.startsWith("has")) {
            Object value = properties.get(name.substring(3));
            return value != null && !(value instanceof Collection && ((Collection<?>) value).isEmpty())
                    && !(value instanceof Map && ((Map<?, ?>) value).isEmpty());
        }
        if (name.startsWith("add")) {
            append(name.substring(3), arguments[0]);
            return method.getReturnType() == boolean.class ? true : null;
        }
        if (name.startsWith("get")) {
            return read(name.substring(3), method.getReturnType());
        }
        throw new UnsupportedOperationException("The test meta lacks " + method);
    }

    private void append(String name, Object value) {
        String list = name.endsWith("s") ? name : name + "s";
        List<Object> longer = new ArrayList<>(asList(properties.getOrDefault(list, Collections.emptyList())));
        if (value instanceof Object[] || value instanceof Iterable) {
            longer.addAll(asList(value));
        } else {
            longer.add(value);
        }
        properties.put(list, longer);
    }

    private Object read(String name, Class<?> returned) {
        Object value = properties.get(name);
        if (value instanceof List) {
            return new ArrayList<>((List<?>) value);
        }
        if (value == null && returned == List.class && !name.equals("Lore")) {
            return new ArrayList<>();
        }
        return value == null && returned == int.class ? Integer.valueOf(0) : value;
    }

    private static List<Object> asList(Object value) {
        if (value instanceof Object[]) {
            return new ArrayList<>(Arrays.asList((Object[]) value));
        }
        List<Object> list = new ArrayList<>();
        ((Iterable<?>) value).forEach(list::add);
        return list;
    }

    private static boolean put(Map<Enchantment, Integer> enchantments, Object[] arguments) {
        return !arguments[1].equals(enchantments.put((Enchantment) arguments[0], (Integer) arguments[1]));
    }

    @SuppressWarnings("unchecked")
    private Map<Enchantment, Integer> map(String name) {
        return (Map<Enchantment, Integer>) properties.computeIfAbsent(name, key -> new LinkedHashMap<>());
    }

    @SuppressWarnings("unchecked")
    private Set<ItemFlag> flags() {
        return (Set<ItemFlag>) properties.computeIfAbsent("ItemFlags", key -> new LinkedHashSet<>());
    }

    private ItemMeta proxy() {
        return (ItemMeta) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, this);
    }

    private static Map<String, Object> propertiesOf(ItemMeta meta) {
        Map<String, Object> present = new HashMap<>();
        if (meta != null) {
            present.putAll(((TestMeta) Proxy.getInvocationHandler(meta)).properties);
        }
        present.values().removeIf(value -> value instanceof Collection && ((Collection<?>) value).isEmpty()
                || value instanceof Map && ((Map<?, ?>) value).isEmpty() || Boolean.FALSE.equals(value));
        return present;
    }

    private static Map<String, Object> copy(Map<String, Object> properties) {
        Map<String, Object> copy = new HashMap<>();
        properties.forEach((name, value) -> copy.put(name, value instanceof Set ? new LinkedHashSet<>((Set<?>) value)
                : value instanceof List ? new ArrayList<>((List<?>) value)
                : value instanceof Map ? new LinkedHashMap<>((Map<?, ?>) value) : value));
        return copy;
    }

    private static Class<? extends ItemMeta> typeOf(Material material) {
        switch (material) {
            case SKULL_ITEM:
                return SkullMeta.class;
            case BANNER:
                return BannerMeta.class;
            case FIREWORK:
                return FireworkMeta.class;
            case FIREWORK_CHARGE:
                return FireworkEffectMeta.class;
            case BOOK_AND_QUILL:
            case WRITTEN_BOOK:
                return BookMeta.class;
            case POTION:
                return PotionMeta.class;
            case ENCHANTED_BOOK:
                return EnchantmentStorageMeta.class;
            case LEATHER_HELMET:
            case LEATHER_CHESTPLATE:
            case LEATHER_LEGGINGS:
            case LEATHER_BOOTS:
                return LeatherArmorMeta.class;
            default:
                return ItemMeta.class;
        }
    }

    private final class Unbreakable extends ItemMeta.Spigot {

        @Override
        public void setUnbreakable(boolean unbreakable) {
            properties.put("Unbreakable", unbreakable);
        }

        @Override
        public boolean isUnbreakable() {
            return Boolean.TRUE.equals(properties.get("Unbreakable"));
        }
    }
}
