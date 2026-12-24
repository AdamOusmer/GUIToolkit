package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.platform.Prompt;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PromptsOnTheServerTest extends ServerTest {

    private static final int ANVIL_RESULT = 2;
    private static final int FIRST_HOTBAR_SLOT = 36;
    private static final int SIGN_HEIGHT = 255;

    private final List<String> answers = new ArrayList<>();

    @Test
    public void anAnvilAnswersWithTheTypedName() {
        ask(Prompt.anvil("Name?"));
        assertEquals("minecraft:anvil", client.windowType());

        client.payload("MC|ItemName", data -> FakeClient.write(data, "a", "Bob"));
        click(ANVIL_RESULT, LEFT, ClickMode.CLICK);

        assertAnswered("Bob");
        assertNull(client.cursor());
    }

    @Test
    public void chatAnswersWithoutBeingSentToOthers() {
        ask(Prompt.chat("Name?"));
        assertNull(client.windowType());

        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, alex.bukkit(), "Bob", Collections.singleton(alex.bukkit()));
        Bukkit.getPluginManager().callEvent(event);
        server.ticks(2);

        assertTrue(event.isCancelled());
        assertAnswered("Bob");
    }

    @Test
    public void aSignAnswersWithTheLinesBelowTheMessage() {
        ask(Prompt.sign("Name?"));
        assertTrue(client.takeReceived().contains("PacketPlayOutOpenSignEditor"));

        client.sign(SIGN_HEIGHT, "Name?", "Bob", "Smith", "");
        server.ticks(2);

        assertAnswered("Bob Smith");
    }

    @Test
    public void aBookAnswersWithItsPages() {
        ask(Prompt.book("Tell"));
        ItemStack book = client.slot(FIRST_HOTBAR_SLOT);
        assertEquals(Material.BOOK_AND_QUILL, book.getType());
        BookMeta written = (BookMeta) book.getItemMeta();
        written.setPages("One", "Two");
        book.setItemMeta(written);

        client.payload("MC|BEdit", data -> FakeClient.writeItem(data, book));
        server.ticks(2);

        assertAnswered("One\nTwo");
        assertNull(alex.bukkit().getInventory().getItem(0));
    }

    @Test
    public void aBookIsShownWithoutReachingTheInventory() {
        ItemStack apple = new ItemStack(Material.APPLE);
        alex.bukkit().getInventory().setItem(0, apple);
        open(Menu.chest(1, "Menu", view -> { }));

        menus.showBook(alex.bukkit(), Arrays.asList("&cRules", "Be kind"));
        server.ticks(2);

        assertEquals(Arrays.asList("§cRules", "Be kind"), client.book());
        assertNull(client.windowType());
        assertEquals(apple, client.slot(FIRST_HOTBAR_SLOT));
        assertEquals(apple, alex.bukkit().getInventory().getItem(0));
    }

    private void ask(Prompt prompt) {
        open(Menu.chest(1, "Menu", view -> view.after(1, () -> view.prompt(prompt, (player, answer) -> answers.add(answer)))));
        server.ticks(3);
    }

    private void assertAnswered(String expected) {
        server.ticks(2);
        assertEquals(Collections.singletonList(expected), answers);
        assertEquals("\"Menu\"", client.title());
        assertEquals("minecraft:container", client.windowType());
    }

    @Test
    public void aTeleportEndsAPrompt() {
        ask(Prompt.chat("Name?"));

        alex.bukkit().teleport(new Location(alex.bukkit().getWorld(), 1, 70, 1));
        server.ticks(2);

        assertEnded();
    }

    @Test
    public void aWindowOfAnotherPluginEndsAPrompt() {
        ask(Prompt.chat("Name?"));

        alex.bukkit().openInventory(Bukkit.createInventory(null, 9, "Other"));
        server.ticks(2);

        assertEnded();
        assertEquals("\"Other\"", client.title());
    }

    @Test
    public void aBookThatLeftTheHandEndsItsPrompt() {
        ask(Prompt.book("Tell"));

        client.rightClickAir(client.slot(FIRST_HOTBAR_SLOT));
        server.ticks(3);
        assertNull(client.windowType());

        client.rightClickAir(new ItemStack(Material.DIRT));
        server.ticks(3);
        assertEquals("minecraft:container", client.windowType());
        assertEquals(Collections.emptyList(), answers);
    }

    private void assertEnded() {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, alex.bukkit(), "Bob", Collections.singleton(alex.bukkit()));
        Bukkit.getPluginManager().callEvent(event);
        server.ticks(2);
        assertFalse(event.isCancelled());
        assertEquals(Collections.emptyList(), answers);
        assertFalse(menus.viewOf(alex.bukkit()).isPresent());
    }
}
