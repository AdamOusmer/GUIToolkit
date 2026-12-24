package com.itsmavey.guitoolkit.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A text from a menu file whose placeholders are filled in anew each time. {@code {{} stands for a single brace.
 */
public final class Text {

    private static final Pattern TOKEN = Pattern.compile("\\{\\{|\\{([^{}]+)}");

    private final List<Placeholder> parts = new ArrayList<>();
    private final boolean fixed;

    Text(String raw, UnaryOperator<String> style, Function<String, Placeholder> placeholders) {
        StringBuilder literal = new StringBuilder();
        boolean onlyLiterals = true;
        int end = 0;
        Matcher token = TOKEN.matcher(raw);
        while (token.find()) {
            literal.append(raw, end, token.start());
            end = token.end();
            String content = token.group(1);
            if (content == null) {
                literal.append('{');
                continue;
            }
            addLiteral(style.apply(literal.toString()));
            literal.setLength(0);
            parts.add(orElse(placeholders.apply(content), token.group()));
            onlyLiterals = false;
        }
        addLiteral(style.apply(literal.append(raw, end, raw.length()).toString()));
        this.fixed = onlyLiterals;
    }

    public String in(MenuContext context) {
        StringBuilder text = new StringBuilder();
        for (Placeholder part : parts) {
            text.append(part.text(context));
        }
        return text.toString();
    }

    boolean isFixed() {
        return fixed;
    }

    private void addLiteral(String literal) {
        if (!literal.isEmpty()) {
            parts.add(context -> literal);
        }
    }

    private static Placeholder orElse(Placeholder placeholder, String fallback) {
        return context -> {
            String text = placeholder.text(context);
            return text == null ? fallback : text;
        };
    }
}
