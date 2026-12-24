package com.itsmavey.guitoolkit.v1_8_R3;

import com.google.common.base.Ticker;
import com.itsmavey.guitoolkit.bukkit.ItemTags;
import com.itsmavey.guitoolkit.bukkit.OpenWindows;
import com.itsmavey.guitoolkit.bukkit.ServerVersion;
import com.itsmavey.guitoolkit.platform.BookViewer;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.platform.SkinSource;
import com.itsmavey.guitoolkit.platform.WindowFactory;
import com.itsmavey.guitoolkit.platform.WindowType;

import java.util.HashMap;
import java.util.Map;

public final class Spigot1_8_R3 implements ServerVersion {

    @Override
    public OpenWindows openWindows() {
        return new NmsOpenWindows();
    }

    @Override
    public ItemTags itemTags() {
        return new NmsItemTags();
    }

    @Override
    public SkinSource skins() {
        return new NmsSkinSource(Ticker.systemTicker());
    }

    @Override
    public BookViewer books() {
        return new NmsBookViewer();
    }

    @Override
    public Map<WindowType, WindowFactory> windows(ItemRenderer items) {
        OpenWindows openWindows = openWindows();
        Map<WindowType, WindowFactory> factories = new HashMap<>();
        factories.put(WindowType.ENCHANTING_TABLE, (viewer, spec, input) ->
                new SpecialWindow(viewer, spec, openWindows,
                        (player, display, resendDetails) -> new EnchantingContainer(player, display)));
        factories.put(WindowType.ANVIL, (viewer, spec, input) ->
                new AnvilWindow(viewer, spec, openWindows, input));
        factories.put(WindowType.BEACON, (viewer, spec, input) ->
                new SpecialWindow(viewer, spec, openWindows,
                        (player, display, resendDetails) -> new BeaconContainer(player, display, input)));
        factories.put(WindowType.MERCHANT, (viewer, spec, input) ->
                new MerchantWindow(viewer, spec, openWindows, input, items));
        return factories;
    }

    @Override
    public Map<Prompt.Kind, PromptProvider> prompts(Scheduler scheduler) {
        Map<Prompt.Kind, PromptProvider> providers = new HashMap<>();
        providers.put(Prompt.Kind.SIGN, (player, prompt, listener) -> {
            player.closeInventory();
            SignPrompt sign = new SignPrompt(player, scheduler, prompt, listener);
            sign.show();
            return sign;
        });
        providers.put(Prompt.Kind.BOOK, (player, prompt, listener) -> {
            player.closeInventory();
            BookPrompt book = new BookPrompt(player, scheduler, prompt, listener);
            book.show();
            return book;
        });
        return providers;
    }
}
