package com.itsmavey.guitoolkit.platform;

import com.itsmavey.guitoolkit.text.Legacy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A question whose answer is text. Every change returns a new prompt.
 */
public final class Prompt {

    public enum Kind { ANVIL, CHAT, SIGN, BOOK }

    private static final int DEFAULT_TIMEOUT_SECONDS = 120;
    private static final int SIGN_MESSAGE_LINES = 3;

    private final Kind kind;
    private final List<String> message;
    private final String initial;
    private final List<Rule> rules;
    private final List<String> cancelWords;
    private final int timeoutSeconds;

    private Prompt(Kind kind, List<String> message, String initial, List<Rule> rules, List<String> cancelWords, int timeoutSeconds) {
        this.kind = kind;
        this.message = message;
        this.initial = initial;
        this.rules = rules;
        this.cancelWords = cancelWords;
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * Asks in an anvil's rename field, which holds at most 30 characters.
     */
    public static Prompt anvil(String title) {
        return of(Kind.ANVIL, title);
    }

    /**
     * Closes the menu and reads the player's next chat message.
     */
    public static Prompt chat(String... message) {
        return of(Kind.CHAT, message).cancelWords("cancel");
    }

    /**
     * Opens the sign editor. The message takes up the first lines, at most three, and the answer joins the others.
     */
    public static Prompt sign(String... lines) {
        if (lines.length > SIGN_MESSAGE_LINES) {
            throw new IllegalArgumentException("A sign message can have " + SIGN_MESSAGE_LINES + " lines, got " + lines.length);
        }
        return of(Kind.SIGN, lines);
    }

    /**
     * Hands the player a book to write in. 1.8 clients only open it when the player right-clicks.
     */
    public static Prompt book(String... message) {
        return of(Kind.BOOK, message);
    }

    private static Prompt of(Kind kind, String... message) {
        List<String> colored = new ArrayList<>(message.length);
        for (String line : message) {
            colored.add(Legacy.colored(line));
        }
        return new Prompt(kind, Collections.unmodifiableList(colored), "", Collections.emptyList(), Collections.emptyList(),
                DEFAULT_TIMEOUT_SECONDS);
    }

    public Prompt initial(String text) {
        return new Prompt(kind, message, text == null ? "" : text, rules, cancelWords, timeoutSeconds);
    }

    /**
     * Asks again, after sending the error to the player, while the answer breaks the rule.
     */
    public Prompt require(Predicate<String> rule, String error) {
        List<Rule> longer = new ArrayList<>(rules);
        longer.add(new Rule(rule, Legacy.colored(error)));
        return new Prompt(kind, message, initial, longer, cancelWords, timeoutSeconds);
    }

    public Prompt cancelWords(String... words) {
        return new Prompt(kind, message, initial, rules, new ArrayList<>(Arrays.asList(words)), timeoutSeconds);
    }

    public Prompt timeoutSeconds(int seconds) {
        if (seconds < 1) {
            throw new IllegalArgumentException("timeout must be at least 1 second, got " + seconds);
        }
        return new Prompt(kind, message, initial, rules, cancelWords, seconds);
    }

    public Kind kind() {
        return kind;
    }

    public List<String> message() {
        return message;
    }

    public String initial() {
        return initial;
    }

    public int timeoutSeconds() {
        return timeoutSeconds;
    }

    public boolean isCancelWord(String answer) {
        return cancelWords.stream().anyMatch(word -> word.equalsIgnoreCase(answer.trim()));
    }

    public Optional<String> errorFor(String answer) {
        return rules.stream().filter(rule -> !rule.test.test(answer)).map(rule -> rule.error).findFirst();
    }

    private static final class Rule {

        private final Predicate<String> test;
        private final String error;

        private Rule(Predicate<String> test, String error) {
            this.test = Objects.requireNonNull(test, "rule");
            this.error = error;
        }
    }
}
