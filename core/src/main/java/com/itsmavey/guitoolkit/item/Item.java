package com.itsmavey.guitoolkit.item;

import com.itsmavey.guitoolkit.text.Legacy;
import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * An immutable description of an item. Every change returns a new description.
 */
public final class Item {

    private static final int PLAYER_HEAD = 3;
    private static final int MAX_AMOUNT = 64;

    private final ItemStack base;
    private String name;
    private List<String> lore;
    private Map<Enchantment, Integer> enchantments = Collections.emptyMap();
    private Set<ItemFlag> flags = Collections.emptySet();
    private Map<String, Object> tags = Collections.emptyMap();
    private List<MetaEdit<?>> edits = Collections.emptyList();
    private Skull skull;
    private String nbt;
    private boolean glow;
    private boolean unbreakable;

    private Item(ItemStack base) {
        this.base = base;
    }

    private Item(Item other, ItemStack base) {
        this(base);
        this.name = other.name;
        this.lore = other.lore;
        this.enchantments = other.enchantments;
        this.flags = other.flags;
        this.tags = other.tags;
        this.edits = other.edits;
        this.skull = other.skull;
        this.nbt = other.nbt;
        this.glow = other.glow;
        this.unbreakable = other.unbreakable;
    }

    public static Item of(Material material) {
        return of(material, 0);
    }

    public static Item of(Material material, int data) {
        return new Item(new ItemStack(Objects.requireNonNull(material, "material"), 1, (short) data));
    }

    public static Item of(Material material, String name, String... lore) {
        return of(material, 0, name, lore);
    }

    public static Item of(Material material, int data, String name, String... lore) {
        return of(material, data).name(name).lore(lore);
    }

    public static Item of(Material material, Component name, Component... lore) {
        return of(material, 0, name, lore);
    }

    public static Item of(Material material, int data, Component name, Component... lore) {
        return of(material, data).name(name).lore(lore);
    }

    public static Item of(ItemStack stack) {
        return new Item(Objects.requireNonNull(stack, "stack").clone());
    }

    public static Item head(Skull skull) {
        return of(Material.SKULL_ITEM, PLAYER_HEAD).skull(skull);
    }

    public static Item head(Skull skull, String name, String... lore) {
        return head(skull).name(name).lore(lore);
    }

    public static Item head(Skull skull, Component name, Component... lore) {
        return head(skull).name(name).lore(lore);
    }

    /**
     * Reads {@code MATERIAL} or {@code MATERIAL:DATA}, such as {@code WOOL:14}.
     */
    public static Optional<Item> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String[] parts = text.trim().split(":", 2);
        Material material = Material.matchMaterial(parts[0]);
        if (material == null) {
            return Optional.empty();
        }
        try {
            int data = parts.length == 1 ? 0 : Integer.parseInt(parts[1].trim());
            return data < 0 || data > Short.MAX_VALUE ? Optional.empty() : Optional.of(of(material, data));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public Item name(String name) {
        return withName(Legacy.colored(Objects.requireNonNull(name, "name")));
    }

    public Item name(Component name) {
        return withName(Legacy.fromItemText(name));
    }

    public Item lore(String... lines) {
        return lore(Arrays.asList(lines));
    }

    public Item lore(Component... lines) {
        List<String> converted = new ArrayList<>(lines.length);
        for (Component line : lines) {
            converted.add(Legacy.fromItemText(line));
        }
        return withLore(converted);
    }

    public Item lore(Collection<String> lines) {
        return withLore(colored(lines));
    }

    public Item addLore(String... lines) {
        List<String> longer = new ArrayList<>(lore());
        longer.addAll(colored(Arrays.asList(lines)));
        return withLore(longer);
    }

    public Item amount(int amount) {
        if (amount < 1 || amount > MAX_AMOUNT) {
            throw new IllegalArgumentException("amount must be between 1 and " + MAX_AMOUNT + ", got " + amount);
        }
        ItemStack copy = base.clone();
        copy.setAmount(amount);
        return new Item(this, copy);
    }

    public Item data(int data) {
        ItemStack copy = base.clone();
        copy.setDurability((short) data);
        return new Item(this, copy);
    }

    public Item enchant(Enchantment enchantment, int level) {
        Item copy = copy();
        copy.enchantments = new LinkedHashMap<>(enchantments);
        copy.enchantments.put(Objects.requireNonNull(enchantment, "enchantment"), level);
        return copy;
    }

    public Item flags(ItemFlag... flags) {
        Item copy = copy();
        copy.flags = new LinkedHashSet<>(this.flags);
        copy.flags.addAll(Arrays.asList(flags));
        return copy;
    }

    public Item glow(boolean glow) {
        Item copy = copy();
        copy.glow = glow;
        return copy;
    }

    public Item unbreakable(boolean unbreakable) {
        Item copy = copy();
        copy.unbreakable = unbreakable;
        return copy;
    }

    public Item skull(Skull skull) {
        Objects.requireNonNull(skull, "skull");
        if (base.getType() != Material.SKULL_ITEM) {
            throw new IllegalArgumentException("Only SKULL_ITEM can have a skull, not " + base.getType());
        }
        Item copy = copy();
        copy.skull = skull;
        return copy;
    }

    /**
     * Stores custom data on the item: text, whole numbers, decimals, booleans, or a list of texts.
     */
    public Item tag(String key, Object value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        if (!(value instanceof String || value instanceof Number || value instanceof Boolean || value instanceof List)) {
            throw new IllegalArgumentException("Tag " + key + " cannot hold a " + value.getClass().getName());
        }
        Item copy = copy();
        copy.tags = new LinkedHashMap<>(tags);
        copy.tags.put(key, value instanceof List ? texts(key, (List<?>) value) : value);
        return copy;
    }

    /**
     * Merges raw NBT written in Mojangson, such as {@code {CustomPotionColor:255}}.
     */
    public Item nbt(String mojangson) {
        Item copy = copy();
        copy.nbt = Objects.requireNonNull(mojangson, "mojangson");
        return copy;
    }

    /**
     * Edits the material's own meta: {@code BannerMeta}, {@code BookMeta}, {@code FireworkMeta}, {@code PotionMeta} and so on.
     * Rendering fails if the material does not have that kind of meta.
     */
    public <M extends ItemMeta> Item meta(Class<M> type, Consumer<? super M> edit) {
        Item copy = copy();
        copy.edits = new ArrayList<>(edits);
        copy.edits.add(new MetaEdit<>(type, edit));
        return copy;
    }

    public ItemStack base() {
        return base.clone();
    }

    public Material material() {
        return base.getType();
    }

    public int amount() {
        return base.getAmount();
    }

    public Optional<String> name() {
        return Optional.ofNullable(name);
    }

    public boolean hasLore() {
        return lore != null;
    }

    public List<String> lore() {
        return lore == null ? Collections.emptyList() : Collections.unmodifiableList(lore);
    }

    public Map<Enchantment, Integer> enchantments() {
        return Collections.unmodifiableMap(enchantments);
    }

    public Set<ItemFlag> flags() {
        return Collections.unmodifiableSet(flags);
    }

    public Map<String, Object> tags() {
        return Collections.unmodifiableMap(tags);
    }

    public Optional<String> nbt() {
        return Optional.ofNullable(nbt);
    }

    public Optional<Skull> skull() {
        return Optional.ofNullable(skull);
    }

    public boolean glowing() {
        return glow;
    }

    public boolean unbreakable() {
        return unbreakable;
    }

    /**
     * Applies every {@link #meta} edit to the given meta.
     */
    public void editMeta(ItemMeta meta) {
        for (MetaEdit<?> edit : edits) {
            edit.apply(base.getType(), meta);
        }
    }

    private Item copy() {
        return new Item(this, base);
    }

    private Item withName(String name) {
        Item copy = copy();
        copy.name = Legacy.withDefaultColor(name, ChatColor.WHITE);
        return copy;
    }

    private Item withLore(List<String> lines) {
        List<String> colored = new ArrayList<>(lines.size());
        for (String line : lines) {
            colored.add(Legacy.withDefaultColor(line, ChatColor.DARK_PURPLE));
        }
        Item copy = copy();
        copy.lore = colored;
        return copy;
    }

    private static List<String> colored(Collection<String> lines) {
        List<String> colored = new ArrayList<>(lines.size());
        for (String line : lines) {
            colored.add(Legacy.colored(Objects.requireNonNull(line, "lore line")));
        }
        return colored;
    }

    private static List<String> texts(String key, List<?> values) {
        List<String> texts = new ArrayList<>(values.size());
        for (Object text : values) {
            if (!(text instanceof String)) {
                throw new IllegalArgumentException("Tag " + key + " can only hold a list of texts, got " + text);
            }
            texts.add((String) text);
        }
        return Collections.unmodifiableList(texts);
    }

    private static final class MetaEdit<M extends ItemMeta> {

        private final Class<M> type;
        private final Consumer<? super M> edit;

        private MetaEdit(Class<M> type, Consumer<? super M> edit) {
            this.type = Objects.requireNonNull(type, "type");
            this.edit = Objects.requireNonNull(edit, "edit");
        }

        private void apply(Material material, ItemMeta meta) {
            if (!type.isInstance(meta)) {
                throw new IllegalArgumentException(material + " has no " + type.getSimpleName());
            }
            edit.accept(type.cast(meta));
        }
    }
}
