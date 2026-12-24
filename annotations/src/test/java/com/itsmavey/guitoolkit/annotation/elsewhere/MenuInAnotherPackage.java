package com.itsmavey.guitoolkit.annotation.elsewhere;

import com.itsmavey.guitoolkit.Click;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.annotation.AnnotatedMenu;
import com.itsmavey.guitoolkit.annotation.Handles;
import com.itsmavey.guitoolkit.annotation.MenuEvent;

public abstract class MenuInAnotherPackage extends AnnotatedMenu {

    protected MenuInAnotherPackage() {
        super(layout -> Menu.chest(1, "Elsewhere", layout));
    }

    @Override
    protected void render(MenuView view) {
    }

    @Handles(MenuEvent.CLICK)
    void buy(Click click) {
    }
}
