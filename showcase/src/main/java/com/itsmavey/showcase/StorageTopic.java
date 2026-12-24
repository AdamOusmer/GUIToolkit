package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.Material;

final class StorageTopic {

    private static final Item FRAME = Item.of(Material.STAINED_GLASS_PANE, 15, " ");
    private static final int PAGE_SIZE = 5;

    private StorageTopic() {
    }

    static Menu menu() {
        Storage sharedChest = Storage.of(7).accept((slot, stack) -> stack.getType() != Material.BARRIER);
        Storage trash = trashCan();
        Storage bigStorage = Storage.of(54);
        return Menu.chest(6, "&6Storage", view -> {
            view.layout(
                    "fffffffff",
                    "f.......f",
                    "ftfffffff",
                    "f<ppppp>f",
                    "fffffffff",
                    "fffffffff");
            view.bind('f', FRAME);

            view.storage('.', sharedChest).placeholder(Item.of(Material.GLASS, " "));
            view.storage('t', trash).placeholder(Item.of(Material.LAVA_BUCKET, "&cDrop items here to delete them"));

            MutableState<Integer> offset = State.of(0);
            view.storage('p', bigStorage).from(offset);
            view.bind('<', Item.of(Material.ARROW, "&aPrevious page"),
                    player -> offset.update(current -> Math.max(0, current - PAGE_SIZE)));
            view.bind('>', Item.of(Material.ARROW, "&aNext page"),
                    player -> offset.update(current -> Math.min(bigStorage.size() - PAGE_SIZE, current + PAGE_SIZE)));

            view.back(4, 5);
        });
    }

    private static Storage trashCan() {
        Storage storage = Storage.of(1);
        storage.adjust(change -> null);
        return storage;
    }
}
