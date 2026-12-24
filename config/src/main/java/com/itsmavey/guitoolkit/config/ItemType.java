package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.item.Item;

/**
 * Reads one kind of item that is not a plain material, such as a head from a head plugin. It is written under the
 * {@code item} key, instead of {@code material}, in the same way as an action.
 */
@FunctionalInterface
public interface ItemType {

    Item create(Settings settings);
}
