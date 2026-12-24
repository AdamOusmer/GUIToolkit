package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.storage.Stacks;
import com.itsmavey.guitoolkit.storage.Transfer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Where one player is: the menu they are in and the prompt they are answering. Moves between menus wait until the
 * current event is over, and only the last one requested happens.
 */
final class Session {

    private final Menus menus;
    private final Player viewer;
    private MenuView current;
    private MenuView overlay;
    private PromptSequence prompt;
    private Runnable pending;
    private boolean switching;
    private boolean dying;

    Session(Menus menus, Player viewer) {
        this.menus = menus;
        this.viewer = viewer;
    }

    Menus menus() {
        return menus;
    }

    Player viewer() {
        return viewer;
    }

    /**
     * The view on screen, or null while there is none.
     */
    MenuView active() {
        if (overlay != null) {
            return overlay;
        }
        return prompt == null ? current : null;
    }

    boolean isActive(MenuView view) {
        return active() == view;
    }

    boolean isLeaving() {
        return pending != null;
    }

    void next(Runnable step) {
        if (menus.isStopped()) {
            return;
        }
        pending = step;
        menus.scheduler().soon(() -> {
            if (pending == step) {
                pending = null;
                menus.guard("change the menu of " + viewer.getName(), step);
            }
        });
    }

    /**
     * Moves on from a view, unless the player has already left it. A view that is still being laid out is shown first.
     */
    void leave(MenuView origin, Runnable step) {
        if (!menus.scheduler().isMainThread()) {
            menus.scheduler().soon(() -> leave(origin, step));
        } else if (origin == current || !origin.wasShown()) {
            next(() -> {
                if (origin == current) {
                    step.run();
                }
            });
        }
    }

    void open(Menu menu, MenuView previous) {
        boolean shown = false;
        try {
            if (viewer.isOnline() && menu.allows(viewer)) {
                MenuView next = new MenuView(this, menu, menu.rows(), previous);
                menu.layOut(next);
                if (!next.isCancelled()) {
                    show(next);
                    shown = true;
                }
            }
        } finally {
            if (!shown) {
                stay();
            }
        }
    }

    void show(MenuView next) {
        MenuView left = current;
        if (moveTo(next)) {
            next.shown(left);
        }
    }

    void resize(MenuView view, int rows) {
        MenuView resized = new MenuView(this, view.menu(), rows, view.previous());
        view.menu().layOut(resized);
        if (!resized.isCancelled()) {
            resized.continueFrom(view);
            moveTo(resized);
        }
    }

    private boolean moveTo(MenuView next) {
        endPrompt();
        MenuView left = current;
        current = next;
        if (!present(next, left)) {
            current = null;
            stow();
            quietly(viewer::closeInventory);
            finishChain(next);
            finishChain(left);
            return false;
        }
        settle(left, next);
        return true;
    }

    void end() {
        MenuView closing = current;
        boolean onScreen = active() != null && active().window().isOpen();
        endPrompt();
        current = null;
        if (onScreen) {
            stow();
            quietly(viewer::closeInventory);
        }
        finishChain(closing);
    }

    void prompt(List<Prompt> prompts, BiConsumer<Player, List<String>> onAnswers) {
        endPrompt();
        stow();
        if (current != null) {
            current.sleep();
        }
        prompt = new PromptSequence(this, prompts, answers -> answered(answers, onAnswers));
        prompt.start();
    }

    /**
     * Shows a menu that belongs to the running prompt, on top of the view that asked.
     */
    void showOverlay(Menu menu) {
        MenuView view = new MenuView(this, menu, menu.rows(), null);
        menu.layOut(view);
        dropOverlay();
        overlay = view;
        if (present(view, null)) {
            view.shown(null);
        } else {
            dropOverlay();
            throw new IllegalStateException("The prompt window did not open");
        }
    }

    void dropOverlay() {
        MenuView dropped = overlay;
        overlay = null;
        if (dropped != null) {
            dropped.finish();
        }
    }

    /**
     * Runs something that closes or replaces the player's window without taking it for the player's own choice.
     */
    void quietly(Runnable action) {
        boolean outer = switching;
        switching = true;
        try {
            action.run();
        } finally {
            switching = outer;
        }
    }

    void closed() {
        if (switching || active() == null) {
            return;
        }
        stow();
        if (overlay != null) {
            dropOverlay();
        } else {
            escaped(current);
        }
    }

    /**
     * Ends a prompt that has no window whose closing would end it.
     */
    void interrupted() {
        PromptSequence interrupted = prompt;
        if (interrupted == null || overlay != null || switching || pending != null) {
            return;
        }
        next(() -> {
            if (prompt == interrupted) {
                interrupted.tellCancelled();
                end();
            }
        });
    }

    /**
     * Until the next tick the player's inventory is lost to them, although they may not count as dead yet.
     */
    void died() {
        dying = true;
        menus.scheduler().soon(() -> dying = false);
        interrupted();
    }

    void quit() {
        pending = null;
        MenuView closing = current;
        endPrompt();
        current = null;
        finishChain(closing);
    }

    private void escaped(MenuView view) {
        if (view.onEscape() == null) {
            current = null;
            finishChain(view);
            return;
        }
        view.sleep();
        if (pending == null) {
            next(() -> {
                if (view != current) {
                    return;
                }
                if (isElsewhere()) {
                    end();
                } else {
                    view.onEscape().run();
                }
            });
        }
    }

    private void answered(Optional<List<String>> answers, BiConsumer<Player, List<String>> onAnswers) {
        MenuView origin = current;
        prompt = null;
        answers.ifPresent(given -> menus.guard("handle an answer of " + viewer.getName(), () -> onAnswers.accept(viewer, given)));
        if (pending == null) {
            next(() -> {
                if (origin == null || origin != current || overlay == null && isElsewhere()) {
                    end();
                } else {
                    show(origin);
                }
            });
        }
    }

    /**
     * Takes over the window of the view before it when it has the same shape, and opens a new window otherwise.
     */
    private boolean present(MenuView view, MenuView before) {
        if (!menus.guard("draw " + view, view::wake)) {
            return false;
        }
        if (before != null && before != view && before.window().isOpen() && view.window().replace(before.window())) {
            return true;
        }
        ItemStack held = Stacks.copy(viewer.getItemOnCursor());
        if (held != null) {
            viewer.setItemOnCursor(null);
        }
        boolean opened = menus.guard("open " + view, () -> quietly(view.window()::open));
        if (held != null) {
            viewer.setItemOnCursor(held);
        }
        return opened && view.window().isOpen();
    }

    private void settle(MenuView left, MenuView next) {
        for (MenuView view = left; view != null && view != next; view = view.previous()) {
            if (next.descendsFrom(view)) {
                view.sleep();
                return;
            }
            view.finish();
        }
    }

    private void stay() {
        if (current != null && prompt == null && !current.window().isOpen()) {
            if (overlay == null && isElsewhere()) {
                end();
            } else {
                show(current);
            }
        }
    }

    private void endPrompt() {
        if (prompt != null) {
            prompt.close();
            prompt = null;
        }
        dropOverlay();
    }

    /**
     * Puts a stack from the cursor into the player's inventory; what does not fit stays, and the server drops it.
     */
    private void stow() {
        ItemStack held = Stacks.copy(viewer.getItemOnCursor());
        if (held != null && !dying) {
            viewer.setItemOnCursor(Transfer.insert(PlayerSlot.inShiftClickOrder(viewer), held));
        }
    }

    private boolean isElsewhere() {
        boolean inOwnWindow = current != null && current.window().isOpen();
        InventoryType open = viewer.getOpenInventory().getType();
        return viewer.isDead() || !inOwnWindow && open != InventoryType.CRAFTING && open != InventoryType.CREATIVE;
    }

    private static void finishChain(MenuView last) {
        for (MenuView view = last; view != null; view = view.previous()) {
            view.finish();
        }
    }
}
