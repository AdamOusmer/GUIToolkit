package com.itsmavey.guitoolkit.config;

@FunctionalInterface
public interface Placeholder {

    /**
     * Null leaves the placeholder as it was written.
     */
    String text(MenuContext context);
}
