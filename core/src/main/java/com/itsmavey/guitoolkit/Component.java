package com.itsmavey.guitoolkit;

/**
 * A widget that covers several slots. Place it like an {@link Element}.
 */
public interface Component {

    int width();

    int height();

    void build(Pane pane);
}
