package com.itsmavey.guitoolkit.config;

/**
 * Reads the declaration of one kind of menu argument, such as {@code {name: amount, type: number, minimum: 1}}.
 */
@FunctionalInterface
public interface ArgumentType {

    Argument create(Settings settings);
}
