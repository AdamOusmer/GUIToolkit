package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import com.itsmavey.guitoolkit.testing.TestWindow;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PromptTest {

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void answerReturnsToTheMenu() {
        List<String> answers = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.chat("Name?"), (player, answer) -> answers.add(answer))));

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);
        assertEquals(1, toolkit.prompts().asked());

        toolkit.prompts().answer("Sword");
        toolkit.scheduler().settle();

        assertEquals(Arrays.asList("Sword"), answers);
        assertSame(view, toolkit.view(player));
    }

    @Test
    public void theHandlerMayNavigateInsteadOfReturningToTheMenu() {
        Menu elsewhere = Menu.chest(1, "Elsewhere", view -> { });
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.chat("Name?"), (answering, answer) -> toolkit.menus().open(answering, elsewhere))));

        toolkit.open(player, menu);
        toolkit.click(player, 0);

        toolkit.prompts().answer("Sword");
        toolkit.scheduler().settle();

        assertEquals("Elsewhere", player.window().title());
    }

    @Test
    public void aCancelWordCancelsThePromptAndReturnsToTheMenu() {
        List<String> answers = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.chat("Name?"), (player, answer) -> answers.add(answer))));

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);

        toolkit.prompts().answer("cancel");
        toolkit.scheduler().settle();

        assertTrue(answers.isEmpty());
        assertSame(view, toolkit.view(player));
        assertFalse(player.messages().isEmpty());
    }

    @Test
    public void retryingAfterAFailedRuleKeepsTheTypedText() {
        Prompt prompt = Prompt.chat("Name?").require(text -> text.length() > 2, "&cToo short");

        toolkit.menus().prompt(player.handle(), prompt, (p, answer) -> { });
        toolkit.scheduler().settle();

        toolkit.prompts().answer("a");
        toolkit.scheduler().settle();

        assertEquals(2, toolkit.prompts().asked());
        assertEquals("a", toolkit.prompts().current().initial());
        assertFalse(player.messages().isEmpty());
    }

    @Test
    public void aTimeoutCancelsThePrompt() {
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.chat("Name?").timeoutSeconds(1), (player, answer) -> { })));

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);
        assertEquals(1, toolkit.prompts().asked());

        toolkit.scheduler().ticks(19);
        assertNotNull(toolkit.prompts().current());

        toolkit.scheduler().tick();

        assertNull(toolkit.prompts().current());
        assertSame(view, toolkit.view(player));
    }

    @Test
    public void severalPromptsAreAskedInARow() {
        List<String> answers = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE), p -> view.prompt(
                Arrays.asList(Prompt.chat("First?"), Prompt.chat("Second?")), (player, given) -> answers.addAll(given))));

        toolkit.open(player, menu);
        toolkit.click(player, 0);
        assertEquals(1, toolkit.prompts().asked());

        toolkit.prompts().answer("one");
        toolkit.scheduler().settle();
        assertEquals(2, toolkit.prompts().asked());
        assertTrue(answers.isEmpty());

        toolkit.prompts().answer("two");
        toolkit.scheduler().settle();

        assertEquals(Arrays.asList("one", "two"), answers);
    }

    @Test
    public void dismissingThePromptCancelsIt() {
        List<String> answers = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.sign("Name?"), (player, answer) -> answers.add(answer))));

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);

        toolkit.prompts().dismiss();
        toolkit.scheduler().settle();

        assertTrue(answers.isEmpty());
        assertSame(view, toolkit.view(player));
    }

    @Test
    public void anAnvilPromptAnswersThroughTypingAndAClickOnTheResultSlot() {
        String[] named = {null};
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.anvil("Name it"), (player, answer) -> named[0] = answer)));

        MenuView view = toolkit.open(player, menu);
        toolkit.click(player, 0);

        TestWindow anvil = player.window();
        anvil.input().renamed("Sword");
        toolkit.scheduler().settle();
        toolkit.click(player, 2);

        assertEquals("Sword", named[0]);
        assertSame(view, toolkit.view(player));
    }

    @Test
    public void aPromptWithoutAMenuEndsAfterAnswering() {
        String[] answer = {null};
        toolkit.menus().prompt(player.handle(), Prompt.chat("Name?"), (p, given) -> answer[0] = given);
        toolkit.scheduler().settle();

        toolkit.prompts().answer("Sword");
        toolkit.scheduler().settle();

        assertEquals("Sword", answer[0]);
        assertNull(toolkit.view(player));
    }

    @Test
    public void quittingDuringAPromptClosesItSafely() {
        toolkit.menus().prompt(player.handle(), Prompt.chat("Name?"), (p, answer) -> { });
        toolkit.scheduler().settle();
        assertEquals(1, toolkit.prompts().asked());

        toolkit.quit(player);

        assertNull(toolkit.prompts().current());
        assertTrue(toolkit.problems().isEmpty());
    }

    @Test
    public void aProviderThatThrowsCancelsThePromptAndIsLogged() {
        List<String> answers = new ArrayList<>();
        Menu menu = Menu.chest(1, "Shop", view -> view.button(0, 0, Item.of(Material.STONE),
                p -> view.prompt(Prompt.chat("Name?"), (player, answer) -> answers.add(answer))));

        MenuView view = toolkit.open(player, menu);
        toolkit.prompts().throwOnNextOpen();
        toolkit.click(player, 0);

        assertEquals(1, toolkit.problems().size());
        assertTrue(answers.isEmpty());
        assertSame(view, toolkit.view(player));
    }

    @Test(expected = IllegalStateException.class)
    public void duplicatePromptRegistrationFails() {
        toolkit.menus().register(Prompt.Kind.CHAT, (p, pr, l) -> () -> { });
    }

    @Test
    public void repliesRunInOrderAndTheMenuComesBack() {
        List<String> events = new ArrayList<>();
        MenuView view = askingWith(answer -> Arrays.asList(
                Reply.run(() -> events.add("first " + answer)), Reply.run(() -> events.add("second"))));

        toolkit.prompts().answer("Sword");
        toolkit.scheduler().settle();

        assertEquals(Arrays.asList("first Sword", "second"), events);
        assertSame(view, toolkit.view(player));
    }

    @Test
    public void aReplyCanKeepAsking() {
        askingWith(answer -> Arrays.asList(answer.isEmpty() ? Reply.askAgain("Sword") : Reply.close()));

        toolkit.prompts().answer("");
        toolkit.scheduler().settle();
        assertEquals(2, toolkit.prompts().asked());
        assertEquals("Sword", toolkit.prompts().current().initial());

        toolkit.prompts().answer("Axe");
        toolkit.scheduler().settle();
        assertNull(toolkit.prompts().current());
        assertNull(toolkit.view(player));
    }

    @Test
    public void repliesThatContradictEachOtherDoNothing() {
        List<String> events = new ArrayList<>();
        MenuView view = askingWith(answer -> Arrays.asList(
                Reply.run(() -> events.add("ran")), Reply.close(), Reply.askAgain(answer)));

        toolkit.prompts().answer("Sword");
        toolkit.scheduler().settle();

        assertTrue(events.isEmpty());
        assertSame(view, toolkit.view(player));
        assertEquals("Only one reply can say what the player sees next", toolkit.problems().get(0).getThrown().getMessage());
    }

    @Test
    public void theCursorItemIsKeptHoweverAnAnvilPromptEnds() {
        List<Runnable> endings = Arrays.asList(
                () -> toolkit.escape(player),
                () -> toolkit.menus().close(player.handle()),
                () -> player.openOther(InventoryType.CHEST),
                () -> toolkit.menus().shutdown());
        for (Runnable ending : endings) {
            toolkit.menus().prompt(player.handle(), Prompt.anvil("Name?"), (answering, answer) -> { });
            toolkit.scheduler().settle();
            player.cursor(new ItemStack(Material.DIRT, 5));

            ending.run();
            toolkit.scheduler().settle();

            assertNull(player.cursor());
            player.close();
        }

        assertEquals(5 * endings.size(), player.count(Material.DIRT));
        assertTrue(player.dropped().isEmpty());
    }

    @Test
    public void theCursorItemIsKeptWhenThePlayerQuitsDuringAnAnvilPrompt() {
        toolkit.menus().prompt(player.handle(), Prompt.anvil("Name?"), (answering, answer) -> { });
        toolkit.scheduler().settle();
        player.cursor(new ItemStack(Material.DIRT, 5));

        toolkit.quit(player);

        assertEquals(5, player.count(Material.DIRT));
        assertTrue(player.dropped().isEmpty());
    }

    private MenuView askingWith(Function<String, List<Reply>> onAnswer) {
        MenuView view = toolkit.open(player, Menu.chest(1, "Shop", layout -> { }));
        view.prompt(Prompt.chat("Name?"), onAnswer);
        toolkit.scheduler().settle();
        return view;
    }

    @Test
    public void anInterruptedPromptEndsWithItsMenu() {
        MenuView view = askingWith(answer -> Arrays.asList(Reply.close()));
        List<String> events = new ArrayList<>();
        view.onClose(closing -> events.add("closed"));

        toolkit.menus().events().interrupted(player.handle());
        toolkit.scheduler().settle();

        assertNull(toolkit.prompts().current());
        assertNull(toolkit.view(player));
        assertEquals(1, player.messages().size());
        assertEquals(Arrays.asList("closed"), events);
    }

    @Test
    public void aMenuWithoutAPromptIsNotInterrupted() {
        MenuView view = toolkit.open(player, Menu.chest(1, "Shop", layout -> { }));

        toolkit.menus().events().interrupted(player.handle());
        toolkit.scheduler().settle();

        assertSame(view, toolkit.view(player));
    }

    @Test
    public void theAnvilResultFollowsTheTypedNameAtOnce() {
        toolkit.menus().prompt(player.handle(), Prompt.anvil("Name?"), (answering, answer) -> { });
        toolkit.scheduler().settle();

        player.window().input().renamed("Sword");

        assertEquals("Sword", player.window().name(2));
    }
}
