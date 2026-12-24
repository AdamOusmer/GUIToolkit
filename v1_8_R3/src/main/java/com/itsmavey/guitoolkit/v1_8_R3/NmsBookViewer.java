package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.BookViewer;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.List;

/**
 * The client only opens a written book that it believes to be in the player's hand, and forgets it once the book is open.
 */
final class NmsBookViewer implements BookViewer {

    private static final String REQUIRED_BY_THE_CLIENT = "-";

    @Override
    public void show(Player viewer, List<String> pages) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        meta.setTitle(REQUIRED_BY_THE_CLIENT);
        meta.setAuthor(REQUIRED_BY_THE_CLIENT);
        meta.setPages(pages);
        book.setItemMeta(meta);
        viewer.closeInventory();
        EntityPlayer player = NmsPlayers.handle(viewer);
        net.minecraft.server.v1_8_R3.ItemStack written = CraftItemStack.asNMSCopy(book);
        NmsPlayers.showInHand(viewer, written);
        player.openBook(written);
        viewer.updateInventory();
    }
}
