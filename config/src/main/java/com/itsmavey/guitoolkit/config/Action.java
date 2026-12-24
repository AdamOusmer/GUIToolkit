package com.itsmavey.guitoolkit.config;

@FunctionalInterface
public interface Action {

    void run(MenuContext context);
}
