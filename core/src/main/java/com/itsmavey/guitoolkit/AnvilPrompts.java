package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.WindowSlot;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.text.Translations;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;

final class AnvilPrompts implements PromptProvider {

    private final Menus menus;

    AnvilPrompts(Menus menus) {
        this.menus = menus;
    }

    @Override
    public OpenPrompt open(Player player, Prompt prompt, Listener listener) {
        String title = prompt.message().isEmpty() ? menus.text(player, Translations.PROMPT_TITLE) : prompt.message().get(0);
        Question question = new Question(prompt, listener);
        menus.session(player).showOverlay(Menu.of(WindowType.ANVIL, title, question::layOut));
        return question::close;
    }

    private static final class Question {

        private static final String BLANK = " ";

        private final Prompt prompt;
        private final Listener listener;
        private boolean settled;

        private Question(Prompt prompt, Listener listener) {
            this.prompt = prompt;
            this.listener = listener;
        }

        private void layOut(MenuView view) {
            view.place(WindowSlot.ANVIL_LEFT, Button.of(paper(prompt.initial())));
            view.place(WindowSlot.ANVIL_RESULT, Button.of(() -> paper(view.typedText().get()).lore(view.text(Translations.PROMPT_CONFIRM))))
                    .onClick(player -> submit(view.typedText().get().trim()));
            view.onClose(player -> dismiss());
        }

        private void submit(String text) {
            if (!text.isEmpty() && !settled) {
                settled = true;
                listener.answered(text);
            }
        }

        private void dismiss() {
            if (!settled) {
                settled = true;
                listener.dismissed();
            }
        }

        private void close() {
            settled = true;
        }

        private static Item paper(String name) {
            String shown = name.isEmpty() ? BLANK : name;
            return Item.of(Material.PAPER).meta(ItemMeta.class, meta -> meta.setDisplayName(shown));
        }
    }
}
