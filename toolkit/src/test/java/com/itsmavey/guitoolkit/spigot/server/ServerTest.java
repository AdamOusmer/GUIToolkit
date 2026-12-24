package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.Menus;
import com.itsmavey.guitoolkit.spigot.GuiToolkit;
import org.junit.After;
import org.junit.Before;

import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

public abstract class ServerTest {

    static final int LEFT = 0;
    static final int RIGHT = 1;

    RealServer server;
    RealPlayer alex;
    FakeClient client;
    Menus menus;

    @Before
    public final void startTheToolkit() {
        server = RealServer.start();
        alex = server.join("Alex");
        client = alex.client();
        menus = GuiToolkit.install(server.plugin());
    }

    @After
    public final void nothingWasLogged() {
        if (server != null) {
            assertEquals("", server.logged().stream()
                    .map(record -> record.getMessage() + " " + record.getThrown()).collect(Collectors.joining("\n")));
        }
    }

    final void open(Menu menu) {
        menus.open(alex.bukkit(), menu);
        server.ticks(2);
    }

    final void click(int slot, int button, ClickMode mode) {
        client.click(slot, button, mode.ordinal());
        server.ticks(2);
    }

    /**
     * How the 1.8 client numbers what the player did.
     */
    enum ClickMode {
        CLICK, SHIFT, NUMBER_KEY, MIDDLE, DROP, DRAG, DOUBLE
    }
}
