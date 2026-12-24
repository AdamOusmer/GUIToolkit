package com.itsmavey.guitoolkit.annotation;

import com.itsmavey.guitoolkit.Click;
import com.itsmavey.guitoolkit.Drag;
import com.itsmavey.guitoolkit.MenuView;
import org.bukkit.entity.Player;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public enum MenuEvent {

    OPEN(Player.class, (view, handler) -> view.onOpen(handler::accept)),
    CLICK(Click.class, (view, handler) -> view.onClick((player, click) -> handler.accept(click))),
    PLAYER_INVENTORY_CLICK(Click.class, (view, handler) -> view.onPlayerInventoryClick((player, click) -> handler.accept(click))),
    OUTSIDE_CLICK(Player.class, (view, handler) -> view.onOutsideClick(handler::accept)),
    DRAG(Drag.class, (view, handler) -> view.onDrag((player, drag) -> handler.accept(drag))),
    CLOSE(Player.class, (view, handler) -> view.onClose(handler::accept));

    private final Class<?> subject;
    private final BiConsumer<MenuView, Consumer<Object>> connection;

    MenuEvent(Class<?> subject, BiConsumer<MenuView, Consumer<Object>> connection) {
        this.subject = subject;
        this.connection = connection;
    }

    Class<?> subject() {
        return subject;
    }

    void connect(MenuView view, Consumer<Object> handler) {
        connection.accept(view, handler);
    }
}
