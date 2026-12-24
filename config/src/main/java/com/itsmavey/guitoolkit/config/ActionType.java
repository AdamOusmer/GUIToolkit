package com.itsmavey.guitoolkit.config;

/**
 * Reads one kind of action. In a menu file it is written as {@code name}, {@code name: value} or a map with a
 * {@code type} and more settings. Read every setting here, so that mistakes show up when the file is loaded.
 */
@FunctionalInterface
public interface ActionType {

    Action create(Settings settings);
}
