package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.State;

import java.util.Objects;
import java.util.function.Function;

/**
 * Writes text across a row, one item per character. The font may return null to leave a cell empty.
 */
public final class Label implements Component {

    private final int length;
    private final State<String> text;
    private final Function<Character, Item> font;

    private Label(int length, State<String> text, Function<Character, Item> font) {
        this.length = length;
        this.text = Objects.requireNonNull(text, "text");
        this.font = Objects.requireNonNull(font, "font");
    }

    public static Label of(String text, Function<Character, Item> font) {
        return new Label(text.length(), State.fixed(text), font);
    }

    public static Label of(int length, State<String> text, Function<Character, Item> font) {
        return new Label(length, text, font);
    }

    @Override
    public int width() {
        return length;
    }

    @Override
    public int height() {
        return 1;
    }

    @Override
    public void build(Pane pane) {
        for (int index = 0; index < length; index++) {
            int position = index;
            pane.item(index, 0, () -> {
                String current = text.get();
                return position < current.length() ? font.apply(current.charAt(position)) : null;
            });
        }
    }
}
