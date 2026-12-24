package com.itsmavey.guitoolkit.platform;

import java.util.Objects;
import java.util.logging.Logger;

/**
 * The outside services the menu engine needs.
 */
public final class Platform {

    private final Scheduler scheduler;
    private final ItemRenderer items;
    private final SkinSource skins;
    private final BookViewer books;
    private final Logger logger;

    public Platform(Scheduler scheduler, ItemRenderer items, SkinSource skins, BookViewer books, Logger logger) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.items = Objects.requireNonNull(items, "items");
        this.skins = Objects.requireNonNull(skins, "skins");
        this.books = Objects.requireNonNull(books, "books");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public Scheduler scheduler() {
        return scheduler;
    }

    public ItemRenderer items() {
        return items;
    }

    public SkinSource skins() {
        return skins;
    }

    public BookViewer books() {
        return books;
    }

    public Logger logger() {
        return logger;
    }
}
