package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.Prompt;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class SignLinesTest {

    @Test
    public void putsTheMessageLinesFirstAndTheInitialTextOnTheFirstFreeLine() {
        Prompt prompt = Prompt.sign("Enter a name").initial("Steve");

        String[] lines = SignLines.initial(prompt);

        assertArrayEquals(new String[]{"Enter a name", "Steve", "", ""}, lines);
    }

    @Test
    public void joinsTheLinesAfterTheMessageWithASpaceTrimmed() {
        Prompt prompt = Prompt.sign("Enter a name");

        String answer = SignLines.answer(prompt, new String[]{"Enter a name", "Steve", "  ", ""});

        assertEquals("Steve", answer);
    }

    @Test
    public void joinsMultipleLeftoverLinesWithASpace() {
        Prompt prompt = Prompt.sign();

        String answer = SignLines.answer(prompt, new String[]{"Steve", "the", "Miner", ""});

        assertEquals("Steve the Miner", answer);
    }

    @Test
    public void anEmptyAnswerStaysEmpty() {
        Prompt prompt = Prompt.sign("Enter a name");

        String answer = SignLines.answer(prompt, new String[]{"Enter a name", "", "", ""});

        assertEquals("", answer);
    }

    @Test
    public void removesWhatANormalClientCannotType() {
        Prompt prompt = Prompt.sign();

        String answer = SignLines.answer(prompt, new String[]{"\u00a7cRed", "a\u0000b", "\u007f", ""});

        assertEquals("cRed ab", answer);
    }
}
