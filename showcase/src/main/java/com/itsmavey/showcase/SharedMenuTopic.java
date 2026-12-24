package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.SharedMenu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import org.bukkit.Material;
import org.bukkit.entity.Player;

final class SharedMenuTopic extends SharedMenu {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");

    private final MutableState<Integer> yes = State.of(0);
    private final MutableState<Integer> no = State.of(0);

    SharedMenuTopic() {
        super(layout -> Menu.chest(3, "&6Shared vote", layout));
    }

    @Override
    protected void render(MenuView view) {
        view.border(FRAME);
        view.item(2, 1, () -> Item.of(Material.EMERALD_BLOCK, "&aYes: " + yes.get()));
        view.item(6, 1, () -> Item.of(Material.REDSTONE_BLOCK, "&cNo: " + no.get()));
        view.button(3, 1, Item.of(Material.WOOL, 5, "&aVote yes"), player -> yes.update(count -> count + 1));
        view.button(5, 1, Item.of(Material.WOOL, 14, "&cVote no"), player -> no.update(count -> count + 1));
        view.button(4, 2, Item.of(Material.BARRIER, "&cEnd the vote for everyone"), player -> forEveryone(MenuView::close));
    }

    @Override
    protected void closed(Player player) {
        player.sendMessage("The vote so far: " + yes.get() + " yes, " + no.get() + " no.");
    }
}
