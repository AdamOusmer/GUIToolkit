package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Click;
import com.itsmavey.guitoolkit.Feature;
import com.itsmavey.guitoolkit.MenuView;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

final class ClickSound implements Feature {

    private final Sound sound;

    ClickSound(Sound sound) {
        this.sound = sound;
    }

    @Override
    public boolean clicked(MenuView view, Click click) {
        Player player = view.viewer();
        player.playSound(player.getEyeLocation(), sound, 1f, 1f);
        return true;
    }
}
