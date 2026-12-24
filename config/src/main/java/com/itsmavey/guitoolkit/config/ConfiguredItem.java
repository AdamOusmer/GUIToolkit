package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.Click;
import com.itsmavey.guitoolkit.Element;
import com.itsmavey.guitoolkit.item.Item;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Supplier;

/**
 * Draws the first alternative the player may see. A click runs what was drawn, unless it is no longer allowed.
 */
final class ConfiguredItem extends Element {

    private final List<ItemTemplate> alternatives;
    private final Supplier<MenuContext> context;
    private ItemTemplate drawn;

    ConfiguredItem(List<ItemTemplate> alternatives, Supplier<MenuContext> context) {
        this.alternatives = alternatives;
        this.context = context;
        alternatives.forEach(alternative -> allow(alternative.clickTypes()));
    }

    @Override
    protected void placed() {
        alternatives.stream().mapToInt(ItemTemplate::refreshTicks).filter(ticks -> ticks > 0).min().ifPresent(this::redrawEvery);
    }

    @Override
    protected Item render() {
        MenuContext now = context.get();
        drawn = alternatives.stream().filter(alternative -> alternative.isVisibleIn(now)).findFirst().orElse(null);
        return drawn == null ? null : drawn.item(now);
    }

    @Override
    protected boolean reactsTo(Click click) {
        return drawn != null && drawn.reactsTo(click.type()) && super.reactsTo(click);
    }

    @Override
    protected void click(Player player, Click click) {
        MenuContext now = context.get();
        if (drawn.isVisibleIn(now)) {
            drawn.click(now, click.type());
        } else {
            redraw();
        }
    }
}
