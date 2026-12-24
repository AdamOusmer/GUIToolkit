package com.itsmavey.guitoolkit.config;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class RegistryTest {

    private final Extensions extensions = new Extensions();

    @Test
    public void ownNamesAreRemembered() {
        ActionType ping = settings -> context -> {
        };
        extensions.actions().register("ping", ping);

        assertEquals(ping, extensions.actions().get("ping").orElse(null));
    }

    @Test
    public void builtInNamesAreTaken() {
        try {
            extensions.actions().register("message", settings -> context -> {
            });
            fail("message was replaced");
        } catch (IllegalStateException e) {
            assertEquals("There already is an action named message", e.getMessage());
        }
    }
}
