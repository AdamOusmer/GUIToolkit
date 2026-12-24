package net.minecraft.server.v1_8_R3;

import com.mojang.authlib.GameProfile;

public abstract class EntityHuman extends EntityLiving {

    public Container activeContainer;
    public Container defaultContainer;
    public PlayerInventory inventory;

    public EntityHuman(World world, GameProfile profile) {
        super(world);
    }

    public native GameProfile getProfile();
}
