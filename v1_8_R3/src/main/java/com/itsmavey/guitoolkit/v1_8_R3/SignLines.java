package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.Prompt;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The prompt's message takes up the first lines of the sign and the answer the others.
 */
final class SignLines {

    private static final int COUNT = 4;

    private SignLines() {
    }

    static String[] initial(Prompt prompt) {
        List<String> message = prompt.message();
        String[] lines = message.toArray(new String[COUNT]);
        Arrays.fill(lines, message.size(), COUNT, "");
        lines[message.size()] = prompt.initial();
        return lines;
    }

    static String answer(Prompt prompt, String[] lines) {
        return Arrays.stream(lines)
                .skip(prompt.message().size())
                .map(TypedText::clean)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.joining(" "));
    }
}
