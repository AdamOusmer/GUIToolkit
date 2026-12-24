package net.minecraft.server.v1_8_R3;

import java.util.ArrayList;

public class MerchantRecipeList extends ArrayList {

    public MerchantRecipeList() {
        super();
    }

    public native void a(PacketDataSerializer serializer);
}
