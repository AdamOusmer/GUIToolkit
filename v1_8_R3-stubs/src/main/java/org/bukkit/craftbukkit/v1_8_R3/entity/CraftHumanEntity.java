package org.bukkit.craftbukkit.v1_8_R3.entity;

import net.minecraft.server.v1_8_R3.EntityHuman;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.entity.HumanEntity;

public abstract class CraftHumanEntity extends CraftLivingEntity implements HumanEntity {

    public CraftHumanEntity(CraftServer server, EntityHuman handle) {
        super(server, handle);
    }
}
