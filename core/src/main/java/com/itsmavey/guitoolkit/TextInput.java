package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * An item that asks for text when clicked, then brings the player back to the menu.
 */
public final class TextInput extends Element {

    private final Item item;
    private final MutableState<String> value;
    private BiConsumer<Player, String> onSubmit = (player, text) -> { };
    private Prompt prompt;

    private TextInput(Item item, MutableState<String> value) {
        this.item = Objects.requireNonNull(item, "item");
        this.value = Objects.requireNonNull(value, "value");
    }

    public static TextInput of(Item item, String initial) {
        return of(item, State.of(initial == null ? "" : initial));
    }

    public static TextInput of(Item item, MutableState<String> value) {
        return new TextInput(item, value);
    }

    /**
     * Replaces the default anvil prompt.
     */
    public TextInput ask(Prompt prompt) {
        this.prompt = Objects.requireNonNull(prompt, "prompt");
        return this;
    }

    public TextInput onSubmit(BiConsumer<Player, String> action) {
        onSubmit = Objects.requireNonNull(action, "action");
        return this;
    }

    public String value() {
        return value.get();
    }

    public TextInput value(String text) {
        value.set(text == null ? "" : text);
        return this;
    }

    @Override
    protected Item render() {
        return item;
    }

    @Override
    protected void click(Player player, Click click) {
        Prompt question = prompt != null ? prompt
                : Prompt.anvil(item.name().orElseGet(() -> view().text(Translations.PROMPT_TITLE)));
        view().prompt(value.get().isEmpty() ? question : question.initial(value.get()), (answering, text) -> {
            value.set(text);
            onSubmit.accept(answering, text);
        });
    }
}
