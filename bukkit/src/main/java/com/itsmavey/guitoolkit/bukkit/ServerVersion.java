package com.itsmavey.guitoolkit.bukkit;

import com.itsmavey.guitoolkit.platform.BookViewer;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import com.itsmavey.guitoolkit.platform.SkinSource;
import com.itsmavey.guitoolkit.platform.WindowFactory;
import com.itsmavey.guitoolkit.platform.WindowType;

import java.util.Map;

/**
 * Everything the Bukkit API cannot do on its own. Supporting another server version means implementing this once more.
 */
public interface ServerVersion {

    OpenWindows openWindows();

    ItemTags itemTags();

    SkinSource skins();

    BookViewer books();

    /**
     * Factories for the windows Bukkit opens wrongly or whose input it does not report.
     */
    Map<WindowType, WindowFactory> windows(ItemRenderer items);

    /**
     * Providers for the prompts Bukkit has no API for.
     */
    Map<Prompt.Kind, PromptProvider> prompts(Scheduler scheduler);
}
