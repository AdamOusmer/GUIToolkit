package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.platform.Prompt;
import com.itsmavey.guitoolkit.platform.PromptProvider;
import com.itsmavey.guitoolkit.platform.Scheduler;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.NBTTagList;
import net.minecraft.server.v1_8_R3.PacketPlayInBlockDig;
import net.minecraft.server.v1_8_R3.PacketPlayInBlockDig.EnumPlayerDigType;
import net.minecraft.server.v1_8_R3.PacketPlayInBlockPlace;
import net.minecraft.server.v1_8_R3.PacketPlayInCustomPayload;
import net.minecraft.server.v1_8_R3.PacketPlayInHeldItemSlot;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.BookMeta;

import java.io.IOException;
import java.util.StringJoiner;

/**
 * Puts a book in the player's hand that only their client knows about. A 1.8 server cannot open it, so the player does.
 */
final class BookPrompt extends PacketPrompt {

    private static final String SAVED = "MC|BEdit";
    private static final String SIGNED = "MC|BSign";
    private static final int TEXT_TAG = 8;

    private final Prompt prompt;

    BookPrompt(Player player, Scheduler scheduler, Prompt prompt, PromptProvider.Listener listener) {
        super(player, scheduler, listener);
        this.prompt = prompt;
    }

    @Override
    void display() {
        org.bukkit.inventory.ItemStack book = new org.bukkit.inventory.ItemStack(Material.BOOK_AND_QUILL);
        BookMeta meta = (BookMeta) book.getItemMeta();
        meta.setLore(prompt.message());
        meta.setPages(prompt.initial());
        book.setItemMeta(meta);
        NmsPlayers.showInHand(player(), CraftItemStack.asNMSCopy(book));
    }

    @Override
    boolean intercept(Object packet) throws IOException {
        if (packet instanceof PacketPlayInCustomPayload) {
            return interceptBook((PacketPlayInCustomPayload) packet);
        }
        if (packet instanceof PacketPlayInHeldItemSlot) {
            answer("");
            return false;
        }
        if (packet instanceof PacketPlayInBlockDig && isDrop((PacketPlayInBlockDig) packet)) {
            answer("");
            return true;
        }
        return packet instanceof PacketPlayInBlockPlace && isHoldingTheBook((PacketPlayInBlockPlace) packet);
    }

    /**
     * Another window or a new item in the hand makes the client forget the book.
     */
    private boolean isHoldingTheBook(PacketPlayInBlockPlace packet) {
        if (CraftItemStack.asCraftMirror(packet.getItemStack()).getType() == Material.BOOK_AND_QUILL) {
            return true;
        }
        answer("");
        return false;
    }

    @Override
    void restore() {
        player().updateInventory();
    }

    private boolean interceptBook(PacketPlayInCustomPayload packet) throws IOException {
        boolean signed = SIGNED.equals(packet.a());
        if (!signed && !SAVED.equals(packet.a())) {
            return false;
        }
        ItemStack book = packet.b().i();
        answer(book == null || !book.hasTag() ? "" : textOf(book.getTag().getList("pages", TEXT_TAG), signed));
        return true;
    }

    private static boolean isDrop(PacketPlayInBlockDig packet) {
        return packet.c() == EnumPlayerDigType.DROP_ITEM || packet.c() == EnumPlayerDigType.DROP_ALL_ITEMS;
    }

    private static String textOf(NBTTagList pages, boolean signed) {
        StringJoiner text = new StringJoiner("\n");
        for (int page = 0; page < pages.size(); page++) {
            String written = pages.getString(page);
            text.add(signed ? IChatBaseComponent.ChatSerializer.a(written).c() : written);
        }
        return TypedText.clean(text.toString());
    }
}
