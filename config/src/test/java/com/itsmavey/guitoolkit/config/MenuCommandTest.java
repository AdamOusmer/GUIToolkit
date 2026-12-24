package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MenuCommandTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    private final TestPlayer player = folder.toolkit.player("Alex");
    private MenuCommand command;

    @Before
    public void loadAMenuWithArguments() {
        folder.with("menus/give.yml", "title: '{argument: mode}'", "type: hopper", "layout: ['     ']",
                "arguments: [{ name: who, type: player }, { name: mode, type: choice, choices: [Fast, Slow] }]");
        command = new MenuCommand(folder.load(), "give");
    }

    @Test
    public void opensTheMenuWithTheTypedArguments() {
        run("Alex", "fast");

        assertEquals("Fast", player.window().title());
    }

    @Test
    public void tellsThePlayerWhatIsWrong() {
        run("Alex", "later");

        assertEquals(Collections.singletonList("mode: later is not one of Fast, Slow"), player.messages());
        assertNull(player.window());
    }

    @Test
    public void completesWhatFitsTheArgument() {
        assertEquals(Collections.singletonList("Alex"), complete("al"));
        assertEquals(Arrays.asList("Fast", "Slow"), complete("Alex", ""));
        assertEquals(Collections.singletonList("Slow"), complete("Alex", "s"));
        assertEquals(Collections.emptyList(), complete("Alex", "Slow", ""));
    }

    private void run(String... typed) {
        command.onCommand(player.handle(), null, "give", typed);
        folder.toolkit.scheduler().settle();
    }

    private List<String> complete(String... typed) {
        return command.onTabComplete(player.handle(), null, "give", typed);
    }
}
