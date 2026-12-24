package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.MenuView;

/**
 * A part of a menu file that code fills in, such as a list that turns pages.
 */
@FunctionalInterface
public interface Content {

    /**
     * Fills the cells the layout marks with this key, for example with {@link MenuView#pages}. Runs once for each opening.
     */
    void place(MenuContext context, MenuView view, char key);
}
