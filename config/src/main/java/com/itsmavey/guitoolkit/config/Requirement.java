package com.itsmavey.guitoolkit.config;

@FunctionalInterface
public interface Requirement {

    boolean test(MenuContext context);
}
