package org.bukkit.craftbukkit.v1_8_R3.entity;

import net.minecraft.server.v1_8_R3.EntityLiving;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.entity.LivingEntity;

public abstract class CraftLivingEntity extends CraftEntity implements LivingEntity {

    public CraftLivingEntity(CraftServer server, EntityLiving handle) {
        super(server, handle);
    }
}
