package com.itsmavey.guitoolkit.config;

import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.Assert.assertTrue;

public class ReadmeTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    @Test
    public void theMenuFileInTheReadmeLoads() throws IOException {
        String readme = new String(Files.readAllBytes(Paths.get("..", "README.md")), StandardCharsets.UTF_8);
        String yaml = readme.split("```yaml\n")[1].split("```")[0];

        assertTrue(folder.with("menus/shop.yml", yaml).load().ids().contains("shop"));
    }
}
