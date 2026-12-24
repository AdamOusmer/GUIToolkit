package com.itsmavey.guitoolkit.annotation;

import com.itsmavey.guitoolkit.MenuView;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

final class HandlerMethods {

    private final Map<MenuEvent, Method> methods = new EnumMap<>(MenuEvent.class);

    private HandlerMethods() {
    }

    static HandlerMethods of(Class<? extends AnnotatedMenu> menu) {
        HandlerMethods handlers = new HandlerMethods();
        for (Class<?> type = menu; type != AnnotatedMenu.class; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                Handles handles = method.getAnnotation(Handles.class);
                if (handles != null) {
                    handlers.add(handles.value(), method);
                }
            }
        }
        return handlers;
    }

    void connect(AnnotatedMenu menu, MenuView view) {
        methods.forEach((event, method) -> event.connect(view, subject -> call(menu, method, subject)));
    }

    private void add(MenuEvent event, Method method) {
        if (!Arrays.equals(method.getParameterTypes(), new Class<?>[]{event.subject()})) {
            throw new IllegalStateException(method + " needs one " + event.subject().getSimpleName() + " parameter to handle " + event);
        }
        Method other = methods.putIfAbsent(event, method);
        if (other != null && !isOverridden(method, other)) {
            throw new IllegalStateException(other + " and " + method + " both handle " + event);
        }
        method.setAccessible(true);
    }

    private static boolean isOverridden(Method inherited, Method method) {
        return inherited.getDeclaringClass() != method.getDeclaringClass()
                && inherited.getName().equals(method.getName())
                && canOverride(method.getDeclaringClass(), inherited);
    }

    private static boolean canOverride(Class<?> heir, Method inherited) {
        int modifiers = inherited.getModifiers();
        return Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers)
                || !Modifier.isPrivate(modifiers) && Objects.equals(inherited.getDeclaringClass().getPackage(), heir.getPackage());
    }

    private static void call(AnnotatedMenu menu, Method method, Object subject) {
        try {
            method.invoke(menu, subject);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(method + " failed", e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
