package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.testing.TestMenus;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A folder of menu files that disappears after the test.
 */
public final class MenuFolder extends TemporaryFolder {

    final TestMenus toolkit = new TestMenus();
    final Extensions extensions = new Extensions();

    MenuFolder with(String file, String... lines) {
        Path target = getRoot().toPath().resolve(file);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }

    /**
     * A hopper whose middle slot, number 2, holds the item x.
     */
    MenuFolder withItem(String... lines) {
        return with("menus/item.yml", "title: Item", "type: hopper", "layout: ['  x  ']", "items:", "  x:",
                "    " + String.join("\n    ", lines));
    }

    ConfiguredMenus load() {
        return ConfiguredMenus.load(toolkit.menus(), getRoot().toPath(), extensions);
    }
}
