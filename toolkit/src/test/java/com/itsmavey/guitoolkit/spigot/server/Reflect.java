package com.itsmavey.guitoolkit.spigot.server;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Reaches classes that exist only in the server jar, which the build may not have.
 */
final class Reflect {

    private static final String NMS = "net.minecraft.server.v1_8_R3.";
    private static final String CRAFT = "org.bukkit.craftbukkit.v1_8_R3.";

    private Reflect() {
    }

    static Class<?> nms(String name) {
        return type(NMS + name);
    }

    static Class<?> craft(String name) {
        return type(CRAFT + name);
    }

    /**
     * Creates an object without running a constructor, because the real ones load a world.
     */
    static Object allocate(Class<?> type) {
        try {
            Field unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            unsafe.setAccessible(true);
            Object instance = unsafe.get(null);
            return instance.getClass().getMethod("allocateInstance", Class.class).invoke(instance, type);
        } catch (ReflectiveOperationException e) {
            throw failure(e);
        }
    }

    static Object create(Class<?> type, Object... arguments) {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (accepts(constructor.getParameterTypes(), arguments)) {
                constructor.setAccessible(true);
                try {
                    return constructor.newInstance(arguments);
                } catch (ReflectiveOperationException e) {
                    throw failure(e);
                }
            }
        }
        throw new AssertionError("No constructor of " + type + " accepts " + Arrays.toString(arguments));
    }

    static Object call(Object target, String name, Object... arguments) {
        return call(target.getClass(), target, name, arguments);
    }

    static Object callStatic(Class<?> type, String name, Object... arguments) {
        return call(type, null, name, arguments);
    }

    /**
     * Finds a method once, for calls that are timed.
     */
    static Method method(Class<?> type, String name, Class<?>... parameters) {
        try {
            Method method = type.getMethod(name, parameters);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            throw failure(e);
        }
    }

    static Object invoke(Method method, Object target, Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (ReflectiveOperationException e) {
            throw failure(e);
        }
    }

    static Object get(Object target, String name) {
        try {
            return field(target.getClass(), name, false).get(target);
        } catch (IllegalAccessException e) {
            throw failure(e);
        }
    }

    static void set(Object target, String name, Object value) {
        set(target.getClass(), target, name, value);
    }

    static void setStatic(Class<?> type, String name, Object value) {
        set(type, null, name, value);
    }

    private static void set(Class<?> type, Object target, String name, Object value) {
        try {
            field(type, name, target == null).set(target, value);
        } catch (IllegalAccessException e) {
            throw failure(e);
        }
    }

    private static Object call(Class<?> type, Object target, String name, Object... arguments) {
        for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
            for (Method method : declaring.getDeclaredMethods()) {
                if (method.getName().equals(name) && !method.isBridge() && accepts(method.getParameterTypes(), arguments)) {
                    method.setAccessible(true);
                    return invoke(method, target, arguments);
                }
            }
        }
        throw new AssertionError("No method " + name + " of " + type + " accepts " + Arrays.toString(arguments));
    }

    static Field field(Class<?> type, String name, boolean isStatic) {
        for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
            for (Field field : declaring.getDeclaredFields()) {
                if (field.getName().equals(name) && Modifier.isStatic(field.getModifiers()) == isStatic) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        throw new AssertionError("No field " + name + " in " + type);
    }

    private static boolean accepts(Class<?>[] parameters, Object... arguments) {
        if (parameters.length != arguments.length) {
            return false;
        }
        for (int index = 0; index < parameters.length; index++) {
            if (arguments[index] != null && !boxed(parameters[index]).isInstance(arguments[index])) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> boxed(Class<?> type) {
        if (type == int.class) {
            return Integer.class;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        return type == long.class ? Long.class : type;
    }

    static Class<?> type(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw failure(e);
        }
    }

    private static AssertionError failure(ReflectiveOperationException e) {
        Throwable cause = e instanceof InvocationTargetException ? e.getCause() : e;
        return new AssertionError(cause.toString(), cause);
    }
}
