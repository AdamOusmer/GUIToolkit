package com.itsmavey.guitoolkit.testing;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Implements a large interface with the few methods a test needs. Calling any other method fails and names it.
 */
public final class Stub implements InvocationHandler {

    private final Class<?> type;
    private final Object behaviour;

    private Stub(Class<?> type, Object behaviour) {
        this.type = type;
        this.behaviour = behaviour;
    }

    public static <T> T of(Class<T> type, Object behaviour) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, new Stub(type, behaviour)));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            switch (method.getName()) {
                case "equals":
                    return proxy == arguments[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                default:
                    return type.getSimpleName() + " stub";
            }
        }
        Method implementation;
        try {
            implementation = behaviour.getClass().getMethod(method.getName(), method.getParameterTypes());
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOperationException("The test stub of " + type.getSimpleName() + " lacks " + method, e);
        }
        implementation.setAccessible(true);
        try {
            return implementation.invoke(behaviour, arguments);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
