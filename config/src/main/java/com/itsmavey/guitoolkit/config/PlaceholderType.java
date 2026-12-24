package com.itsmavey.guitoolkit.config;

/**
 * Reads one kind of placeholder. {@code {top: 3}} passes 3 as the argument and {@code {balance}} passes null. An
 * {@link IllegalArgumentException} is reported with the place in the file.
 */
@FunctionalInterface
public interface PlaceholderType {

    Placeholder create(String argument);
}
