package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;

/**
 * Chooses the items of {@link Pages#toolbar(int, Toolbar)}. Write it once and use it in every menu.
 */
@FunctionalInterface
public interface Toolbar {

    /**
     * Returns null to use the default item. Pages count from 1; PREVIOUS and NEXT receive the page they lead to.
     */
    Item item(Role role, int page, int pages);

    enum Role {
        PREVIOUS, PAGE, NEXT
    }
}
