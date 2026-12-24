package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.Observer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * One slot of a menu. Extend it to make a new widget: a state read by {@link #render()} redraws the slot when it changes.
 */
public abstract class Element {

    private static final Set<ClickType> USUAL_CLICKS =
            EnumSet.of(ClickType.LEFT, ClickType.RIGHT, ClickType.SHIFT_LEFT, ClickType.SHIFT_RIGHT, ClickType.MIDDLE);

    private final Observer observer = new Observer(this::redraw);
    private final Rules<ClickType> clicks = new Rules<>(ClickType.class);
    private MenuView view;
    private int slot;
    private boolean failed;
    private Object drawnKey;
    private ItemStack drawn;
    private Element below;
    private Timer redrawing;

    protected Element() {
    }

    /**
     * Returns null to let whatever lies underneath show through.
     */
    protected abstract Item render();

    /**
     * While this stays equal to its last value, {@link #render()} is skipped and the last look is kept. Null always
     * renders.
     */
    protected Object renderKey() {
        return null;
    }

    protected void click(Player player, Click click) {
    }

    /**
     * Called once this element has a menu, before it is first drawn.
     */
    protected void placed() {
    }

    /**
     * Lets more kinds of click through. A fast double click always arrives as two left clicks first, so a widget that
     * accepts DOUBLE_CLICK sees it as a third click.
     */
    protected final void allow(ClickType... types) {
        clicks.set(true, types);
    }

    protected final void deny(ClickType... types) {
        clicks.set(false, types);
    }

    protected final MenuView view() {
        if (view == null) {
            throw new IllegalStateException("This element is not placed in a menu");
        }
        return view;
    }

    protected final boolean isPlaced() {
        return view != null;
    }

    protected final void redraw() {
        MenuView current = view;
        if (current != null) {
            current.invalidate(this);
        }
    }

    /**
     * Redraws this element at its own pace while it is on screen, for looks that depend on something other than a state.
     * Calling it again replaces the earlier pace.
     */
    protected final Timer redrawEvery(int ticks) {
        stopRedrawing();
        redrawing = view().timer(ticks, this::redraw);
        return redrawing;
    }

    /**
     * Returns false for clicks that do nothing. They never reach the element and do not start the menu's cooldown.
     */
    protected boolean reactsTo(Click click) {
        Optional<Boolean> rule = clicks.find(click.type());
        if (!rule.isPresent()) {
            rule = view.clicks().rule(click.type());
        }
        return rule.orElseGet(() -> USUAL_CLICKS.contains(click.type()));
    }

    void clicked(Click click) {
        click(click.player(), click);
    }

    ItemStack draw() {
        try {
            if (drawnKey == null || !drawnKey.equals(renderKey())) {
                drawn = observer.observe(this::paintWithKey);
            }
            failed = false;
            return drawn;
        } catch (RuntimeException | LinkageError e) {
            if (!failed) {
                failed = true;
                view.menus().report("draw an item in " + view, e);
            }
            return null;
        }
    }

    private ItemStack paintWithKey() {
        drawnKey = null;
        Object key = renderKey();
        ItemStack stack = paint();
        drawnKey = key;
        return stack;
    }

    ItemStack paint() {
        Item item = render();
        return item == null ? null : view.menus().painter().paint(item);
    }

    /**
     * True when this element keeps its slot even while it draws nothing.
     */
    boolean ownsEmptySlot() {
        return false;
    }

    void attach(MenuView view, int slot) {
        if (this.view != null) {
            throw new IllegalStateException("This element is already placed");
        }
        this.view = view;
        this.slot = slot;
        placed();
    }

    void detach() {
        rest();
        stopRedrawing();
        view = null;
    }

    void rest() {
        drawnKey = null;
        observer.release();
    }

    void moveTo(int slot) {
        this.slot = slot;
    }

    int slot() {
        return slot;
    }

    Element below() {
        return below;
    }

    void placeOver(Element below) {
        this.below = below;
    }

    private void stopRedrawing() {
        if (redrawing != null) {
            redrawing.cancel();
        }
    }
}
