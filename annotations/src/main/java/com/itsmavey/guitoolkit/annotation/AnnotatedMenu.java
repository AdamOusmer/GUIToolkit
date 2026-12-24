package com.itsmavey.guitoolkit.annotation;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuTemplate;
import com.itsmavey.guitoolkit.MenuView;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A {@link MenuTemplate} whose methods marked with {@link Handles} handle events. Creating it fails when a marked method
 * takes the wrong parameter or when two methods handle the same event.
 */
public abstract class AnnotatedMenu extends MenuTemplate {

    private final HandlerMethods handlers = HandlerMethods.of(getClass());

    protected AnnotatedMenu(Function<Consumer<MenuView>, Menu> window) {
        super(window);
    }

    @Override
    protected final void layOut(MenuView view) {
        handlers.connect(this, view);
        super.layOut(view);
    }
}
