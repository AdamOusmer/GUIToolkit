package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import org.bukkit.Material;

import java.util.Arrays;

final class PromptsTopic {

    private PromptsTopic() {
    }

    static Menu menu() {
        return Menu.chest(1, "&6Prompts", view -> {
            view.button(0, 0, Item.of(Material.ANVIL, "&eAnvil prompt"), player -> view.prompt(Prompt.anvil("Type a name"),
                    (answering, text) -> answering.sendMessage("You typed: " + text)));

            view.button(1, 0, Item.of(Material.PAPER, "&eChat prompt"),
                    player -> view.prompt(Prompt.chat("Type something in chat, or \"cancel\"."),
                            (answering, text) -> answering.sendMessage("You said: " + text)));

            view.button(2, 0, Item.of(Material.SIGN, "&eSign prompt"), player -> view.prompt(Prompt.sign("Edit this sign"),
                    (answering, text) -> answering.sendMessage("Sign said: " + text)));

            view.button(3, 0, Item.of(Material.BOOK_AND_QUILL, "&eBook prompt"), player -> view.prompt(Prompt.book("Write something"),
                    (answering, text) -> answering.sendMessage("Book said: " + text)));

            view.button(4, 0, Item.of(Material.WRITTEN_BOOK, "&eTwo questions"), player -> view.prompt(Arrays.asList(
                    Prompt.chat("First, your favourite colour:"),
                    Prompt.chat("Now a number from 1 to 10:")
                            .require(text -> text.matches("([1-9]|10)"), "That is not a number from 1 to 10.")),
                    (answering, answers) -> answering.sendMessage("Colour: " + answers.get(0) + ", number: " + answers.get(1))));
        });
    }
}
