package com.itsmavey.guitoolkit.config;

/**
 * Reads one kind of content, written under the {@code content} key of an item in the same way as an action.
 */
@FunctionalInterface
public interface ContentType {

    Content create(Settings settings);
}
