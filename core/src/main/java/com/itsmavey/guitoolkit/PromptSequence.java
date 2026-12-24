package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.state.Subscription;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Asks one or more prompts in order. Each question is settled once, by whichever comes first: an answer, a dismissal or
 * the timeout.
 */
final class PromptSequence {

    private static final int TICKS_PER_SECOND = 20;

    private final Session session;
    private final Menus menus;
    private final Player player;
    private final List<Prompt> prompts;
    private final Consumer<Optional<List<String>>> onDone;
    private final List<String> answers = new ArrayList<>();
    private PromptProvider.OpenPrompt open;
    private Subscription timeout;
    private int question;
    private boolean closed;

    PromptSequence(Session session, List<Prompt> prompts, Consumer<Optional<List<String>>> onDone) {
        if (prompts.isEmpty()) {
            throw new IllegalArgumentException("At least one prompt is needed");
        }
        this.session = session;
        this.menus = session.menus();
        this.player = session.viewer();
        this.prompts = prompts;
        this.onDone = onDone;
    }

    void start() {
        ask(prompts.get(0));
    }

    /**
     * Nothing on screen shows that a chat prompt is over.
     */
    void tellCancelled() {
        if (prompts.get(answers.size()).kind() == Prompt.Kind.CHAT) {
            player.sendMessage(menus.text(player, Translations.PROMPT_CANCELLED));
        }
    }

    void close() {
        closed = true;
        if (timeout != null) {
            timeout.cancel();
        }
        if (open != null) {
            open.close();
        }
    }

    private void ask(Prompt prompt) {
        int asked = ++question;
        timeout = menus.scheduler().later(prompt.timeoutSeconds() * TICKS_PER_SECOND, () -> settle(asked, () -> {
            open.close();
            cancel();
        }));
        boolean opened = menus.guard("ask " + player.getName() + " for text", () -> session.quietly(() -> {
            session.dropOverlay();
            PromptProvider.OpenPrompt shown = menus.prompts(prompt.kind()).open(player, prompt, new PromptProvider.Listener() {

                @Override
                public void answered(String text) {
                    settle(asked, () -> receive(prompt, text));
                }

                @Override
                public void dismissed() {
                    settle(asked, PromptSequence.this::cancel);
                }
            });
            if (asked == question) {
                open = shown;
            }
        }));
        if (!opened) {
            settle(asked, this::cancel);
        }
    }

    private void settle(int asked, Runnable outcome) {
        if (closed || asked != question) {
            return;
        }
        question++;
        timeout.cancel();
        outcome.run();
    }

    private void receive(Prompt prompt, String text) {
        if (prompt.isCancelWord(text)) {
            cancel();
            return;
        }
        Optional<String> error = prompt.errorFor(text);
        if (error.isPresent()) {
            player.sendMessage(error.get());
            askSoon(prompt.initial(text));
            return;
        }
        answers.add(text);
        if (answers.size() < prompts.size()) {
            askSoon(prompts.get(answers.size()));
        } else {
            onDone.accept(Optional.of(answers));
        }
    }

    private void askSoon(Prompt prompt) {
        menus.scheduler().soon(() -> {
            if (!closed) {
                ask(prompt);
            }
        });
    }

    private void cancel() {
        tellCancelled();
        onDone.accept(Optional.empty());
    }
}
