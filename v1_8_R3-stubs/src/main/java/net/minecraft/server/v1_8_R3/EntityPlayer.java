package net.minecraft.server.v1_8_R3;

import com.mojang.authlib.GameProfile;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;

public abstract class EntityPlayer extends EntityHuman implements ICrafting {

    public PlayerConnection playerConnection;
    public int ping;

    public EntityPlayer(MinecraftServer server, WorldServer world, GameProfile profile, PlayerInteractManager manager) {
        super(world, profile);
    }

    public native CraftPlayer getBukkitEntity();

    public native int nextContainerCounter();

    public native void updateInventory(Container container);

    public native void openBook(ItemStack stack);

    public native void setContainerData(Container container, int id, int value);
}
