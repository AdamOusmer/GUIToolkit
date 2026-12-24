package com.itsmavey.guitoolkit.v1_8_R3;

import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.IMerchant;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.MerchantRecipe;
import net.minecraft.server.v1_8_R3.MerchantRecipeList;

final class NoMerchant implements IMerchant {

    @Override
    public void a_(EntityHuman human) {
    }

    @Override
    public EntityHuman v_() {
        return null;
    }

    @Override
    public MerchantRecipeList getOffers(EntityHuman human) {
        return new MerchantRecipeList();
    }

    @Override
    public void a(MerchantRecipe recipe) {
    }

    @Override
    public void a_(ItemStack stack) {
    }

    @Override
    public IChatBaseComponent getScoreboardDisplayName() {
        return new ChatComponentText("");
    }
}
