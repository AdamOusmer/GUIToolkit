package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * The object whose fields and methods menu files may name.
 */
final class Owner {

    private static final Class<?>[] CONTENT_PARAMETERS = {MenuContext.class, MenuView.class, char.class};

    private final Object instance;

    Owner(Object instance) {
        this.instance = Objects.requireNonNull(instance, "owner");
    }

    Consumer<Menu> field(String name) {
        Field field = find(type -> Arrays.stream(type.getDeclaredFields()).filter(declared -> declared.getName().equals(name)))
                .orElseThrow(() -> new IllegalArgumentException(typeName() + " has no field " + name));
        if (field.getType() != Menu.class || Modifier.isFinal(field.getModifiers())) {
            throw new IllegalArgumentException(typeName() + "." + name + " must be a Menu and not final");
        }
        field.setAccessible(true);
        return menu -> {
            try {
                field.set(instance, menu);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    Content method(String name) {
        Method method = find(type -> Arrays.stream(type.getDeclaredMethods())
                .filter(declared -> declared.getName().equals(name) && Arrays.equals(declared.getParameterTypes(), CONTENT_PARAMETERS)))
                .orElseThrow(() -> new IllegalArgumentException(
                        typeName() + " has no method " + name + "(MenuContext, MenuView, char)"));
        method.setAccessible(true);
        return (context, view, key) -> call(method, context, view, key);
    }

    private void call(Method method, Object... arguments) {
        try {
            method.invoke(instance, arguments);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(method.getName() + " failed", e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private String typeName() {
        return instance.getClass().getSimpleName();
    }

    private <M> Optional<M> find(Function<Class<?>, Stream<M>> members) {
        Optional<M> found = Optional.empty();
        for (Class<?> type = instance.getClass(); type != null && !found.isPresent(); type = type.getSuperclass()) {
            found = members.apply(type).findFirst();
        }
        return found;
    }
}
