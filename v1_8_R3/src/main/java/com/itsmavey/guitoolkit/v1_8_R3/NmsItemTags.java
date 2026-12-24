package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.bukkit.ItemTags;
import net.minecraft.server.v1_8_R3.MojangsonParseException;
import net.minecraft.server.v1_8_R3.MojangsonParser;
import net.minecraft.server.v1_8_R3.NBTBase;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagList;
import net.minecraft.server.v1_8_R3.NBTTagString;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

final class NmsItemTags implements ItemTags {

    private static final String CUSTOM = "guitoolkit";
    private static final String ENCHANTMENTS = "ench";
    private static final int BYTE = 1;
    private static final int LONG = 4;
    private static final int DOUBLE = 6;
    private static final int TEXT = 8;
    private static final int LIST = 9;
    private static final int COMPOUND = 10;

    @Override
    public boolean isItem(Material material) {
        return CraftItemStack.asNMSCopy(new ItemStack(material)) != null;
    }

    @Override
    public ItemStack merge(ItemStack stack, String mojangson) {
        NBTTagCompound added = parse(mojangson);
        return edit(stack, tag -> addMissing(tag, added));
    }

    @Override
    public ItemStack write(ItemStack stack, Map<String, Object> tags) {
        return edit(stack, tag -> {
            NBTTagCompound custom = tag.getCompound(CUSTOM);
            tags.forEach((key, value) -> write(custom, key, value));
            tag.set(CUSTOM, custom);
        });
    }

    @Override
    public Optional<Object> read(ItemStack stack, String key) {
        NBTTagCompound custom = tagOf(stack).getCompound(CUSTOM);
        return custom.hasKey(key) ? Optional.of(read(custom, key)) : Optional.empty();
    }

    @Override
    public ItemStack glow(ItemStack stack) {
        return edit(stack, tag -> {
            if (!tag.hasKey(ENCHANTMENTS)) {
                tag.set(ENCHANTMENTS, new NBTTagList());
            }
        });
    }

    @Override
    public ItemStack texture(ItemStack head, String base64) {
        NBTTagCompound property = new NBTTagCompound();
        property.setString("Value", base64);
        NBTTagList textures = new NBTTagList();
        textures.add(property);
        NBTTagCompound properties = new NBTTagCompound();
        properties.set("textures", textures);
        NBTTagCompound owner = new NBTTagCompound();
        owner.setString("Id", UUID.nameUUIDFromBytes(base64.getBytes(StandardCharsets.UTF_8)).toString());
        owner.set("Properties", properties);
        return edit(head, tag -> tag.set("SkullOwner", owner));
    }

    @Override
    public Optional<String> texture(ItemStack head) {
        NBTTagList textures = tagOf(head).getCompound("SkullOwner").getCompound("Properties").getList("textures", COMPOUND);
        return textures.isEmpty() ? Optional.empty() : Optional.of(textures.get(0).getString("Value"));
    }

    private static NBTTagCompound tagOf(ItemStack stack) {
        net.minecraft.server.v1_8_R3.ItemStack copy = CraftItemStack.asNMSCopy(stack);
        return copy == null || !copy.hasTag() ? new NBTTagCompound() : copy.getTag();
    }

    /**
     * Returns a mirror, because a copy goes through Bukkit's item meta, which drops an empty list of enchantments.
     */
    private static ItemStack edit(ItemStack stack, Consumer<NBTTagCompound> change) {
        net.minecraft.server.v1_8_R3.ItemStack copy = CraftItemStack.asNMSCopy(stack);
        NBTTagCompound tag = copy.hasTag() ? copy.getTag() : new NBTTagCompound();
        change.accept(tag);
        copy.setTag(tag);
        return CraftItemStack.asCraftMirror(copy);
    }

    private static NBTTagCompound parse(String mojangson) {
        try {
            return MojangsonParser.parse(mojangson);
        } catch (MojangsonParseException e) {
            throw new IllegalArgumentException("Not valid Mojangson: " + mojangson, e);
        }
    }

    private static void addMissing(NBTTagCompound target, NBTTagCompound added) {
        for (Object key : added.c()) {
            String name = (String) key;
            NBTBase existing = target.get(name);
            if (existing == null) {
                target.set(name, added.get(name));
            } else if (existing instanceof NBTTagCompound && added.get(name) instanceof NBTTagCompound) {
                addMissing((NBTTagCompound) existing, added.getCompound(name));
            }
        }
    }

    private static void write(NBTTagCompound custom, String key, Object value) {
        if (value instanceof String) {
            custom.setString(key, (String) value);
        } else if (value instanceof Boolean) {
            custom.setBoolean(key, (Boolean) value);
        } else if (value instanceof Double || value instanceof Float || value instanceof BigDecimal) {
            custom.setDouble(key, ((Number) value).doubleValue());
        } else if (value instanceof Number) {
            custom.setLong(key, ((Number) value).longValue());
        } else if (value instanceof List) {
            NBTTagList texts = new NBTTagList();
            ((List<?>) value).forEach(text -> texts.add(new NBTTagString((String) text)));
            custom.set(key, texts);
        } else {
            throw new IllegalArgumentException("The tag " + key + " cannot hold a " + value.getClass().getName());
        }
    }

    private static Object read(NBTTagCompound custom, String key) {
        int type = custom.get(key).getTypeId();
        switch (type) {
            case BYTE:
                return custom.getBoolean(key);
            case LONG:
                return custom.getLong(key);
            case DOUBLE:
                return custom.getDouble(key);
            case TEXT:
                return custom.getString(key);
            case LIST:
                return texts(custom.getList(key, TEXT));
            default:
                throw new IllegalStateException("The tag " + key + " has the unknown type " + type);
        }
    }

    private static List<String> texts(NBTTagList list) {
        List<String> texts = new ArrayList<>(list.size());
        for (int index = 0; index < list.size(); index++) {
            texts.add(list.getString(index));
        }
        return texts;
    }
}
