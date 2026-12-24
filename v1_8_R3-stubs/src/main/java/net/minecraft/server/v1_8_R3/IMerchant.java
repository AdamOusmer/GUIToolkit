package net.minecraft.server.v1_8_R3;

public interface IMerchant {

    void a_(EntityHuman human);

    EntityHuman v_();

    MerchantRecipeList getOffers(EntityHuman human);

    void a(MerchantRecipe recipe);

    void a_(ItemStack stack);

    IChatBaseComponent getScoreboardDisplayName();
}
