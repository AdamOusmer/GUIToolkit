package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import com.itsmavey.guitoolkit.testing.TestScheduler;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ChatPromptsTest {

    private final TestScheduler scheduler = new TestScheduler();
    private final ChatPrompts prompts = new ChatPrompts(scheduler);
    private final RecordingListener listener = new RecordingListener();
    private TestPlayer player;

    @Before
    public void createAPlayer() {
        player = new TestMenus().player("someone");
    }

    @Test
    public void sendsTheMessageAndClosesTheWindow() {
        player.openOther(InventoryType.CHEST);
        prompts.open(player.handle(), Prompt.chat("Type something"), listener);
        assertEquals(Collections.singletonList("Type something"), player.messages());
        assertEquals(InventoryType.CRAFTING, player.handle().getOpenInventory().getType());
    }

    @Test
    public void sendsNothingWhenThePromptHasNoMessage() {
        prompts.open(player.handle(), Prompt.chat(), listener);
        assertTrue(player.messages().isEmpty());
    }

    @Test
    public void capturesExactlyOneAnswerAndHopsToTheMainThread() {
        prompts.open(player.handle(), Prompt.chat(), listener);

        AsyncPlayerChatEvent first = chatEvent("first answer");
        prompts.onChat(first);
        assertTrue(first.isCancelled());
        assertNull(listener.answer);

        scheduler.settle();
        assertEquals("first answer", listener.answer);

        AsyncPlayerChatEvent second = chatEvent("goes to public chat");
        prompts.onChat(second);
        assertFalse(second.isCancelled());
    }

    @Test
    public void removesThePendingQuestionWhenClosed() {
        PromptProvider.OpenPrompt open = prompts.open(player.handle(), Prompt.chat(), listener);
        open.close();
        AsyncPlayerChatEvent event = chatEvent("too late");
        prompts.onChat(event);
        assertFalse(event.isCancelled());
    }

    @Test
    public void aNewQuestionReplacesTheOldOneInsteadOfBeingRemovedByIt() {
        PromptProvider.OpenPrompt firstOpen = prompts.open(player.handle(), Prompt.chat(), listener);
        RecordingListener secondListener = new RecordingListener();
        prompts.open(player.handle(), Prompt.chat(), secondListener);
        firstOpen.close();

        AsyncPlayerChatEvent event = chatEvent("answer");
        prompts.onChat(event);
        assertTrue(event.isCancelled());
        scheduler.settle();
        assertEquals("answer", secondListener.answer);
        assertNull(listener.answer);
    }

    private AsyncPlayerChatEvent chatEvent(String message) {
        return new AsyncPlayerChatEvent(false, player.handle(), message, Collections.emptySet());
    }

    private static final class RecordingListener implements PromptProvider.Listener {

        private String answer;

        @Override
        public void answered(String text) {
            answer = text;
        }

        @Override
        public void dismissed() {
        }
    }
}
