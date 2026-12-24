package com.itsmavey.guitoolkit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Makes a method of an {@link AnnotatedMenu} handle one kind of event. The method takes what the event is about: a
 * {@code Click}, a {@code Drag}, or a {@code Player} for the others.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Handles {

    MenuEvent value();
}
