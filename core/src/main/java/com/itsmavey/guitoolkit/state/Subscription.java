package com.itsmavey.guitoolkit.state;

@FunctionalInterface
public interface Subscription {

    void cancel();
}
