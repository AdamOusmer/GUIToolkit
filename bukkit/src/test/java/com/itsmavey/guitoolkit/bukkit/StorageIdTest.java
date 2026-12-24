package com.itsmavey.guitoolkit.bukkit;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StorageIdTest {

    @Test
    public void keepsLettersDigitsDashAndUnderscore() {
        assertEquals("Player-1_data.dat", StorageId.fileName("Player-1_data"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsPathSeparators() {
        StorageId.fileName("../secret");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSlashes() {
        StorageId.fileName("a/b");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDots() {
        StorageId.fileName("a.b");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSpaces() {
        StorageId.fileName("a b");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTheEmptyId() {
        StorageId.fileName("");
    }

    @Test(expected = NullPointerException.class)
    public void rejectsANullId() {
        StorageId.fileName(null);
    }
}
