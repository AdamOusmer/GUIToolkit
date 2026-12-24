package com.itsmavey.guitoolkit.v1_8_R3;

import com.itsmavey.guitoolkit.bukkit.OpenWindows;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.ItemRenderer;
import com.itsmavey.guitoolkit.platform.Trade;
import com.itsmavey.guitoolkit.platform.WindowInput;
import com.itsmavey.guitoolkit.platform.WindowSpec;
import io.netty.buffer.Unpooled;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.MerchantRecipe;
import net.minecraft.server.v1_8_R3.MerchantRecipeList;
import net.minecraft.server.v1_8_R3.PacketDataSerializer;
import net.minecraft.server.v1_8_R3.PacketPlayOutCustomPayload;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

final class MerchantWindow extends SpecialWindow {

    private static final String TRADES_CHANNEL = "MC|TrList";
    private static final int MAX_USES = 1;

    private final ItemRenderer items;
    private List<Trade> trades = Collections.emptyList();

    MerchantWindow(Player viewer, WindowSpec spec, OpenWindows openWindows, WindowInput input, ItemRenderer items) {
        super(viewer, spec, openWindows, (player, display, resendDetails) -> new MerchantContainer(player, display, input));
        this.items = items;
    }

    @Override
    public void trades(List<Trade> trades) {
        this.trades = trades;
        if (isOpen()) {
            sendTrades();
        }
    }

    @Override
    protected void resendDetails() {
        super.resendDetails();
        sendTrades();
    }

    private void sendTrades() {
        EntityPlayer player = NmsPlayers.handle(viewer());
        MerchantRecipeList recipes = new MerchantRecipeList();
        for (Trade trade : trades) {
            recipes.add(recipe(trade));
        }
        PacketDataSerializer data = new PacketDataSerializer(Unpooled.buffer());
        data.writeInt(player.activeContainer.windowId);
        recipes.a(data);
        player.playerConnection.sendPacket(new PacketPlayOutCustomPayload(TRADES_CHANNEL, data));
    }

    private MerchantRecipe recipe(Trade trade) {
        return new MerchantRecipe(
                render(trade.firstCost()),
                trade.secondCost().map(this::render).orElse(null),
                render(trade.result()),
                trade.isSoldOut() ? MAX_USES : 0,
                MAX_USES);
    }

    private ItemStack render(Item item) {
        return CraftItemStack.asNMSCopy(items.render(item));
    }
}
