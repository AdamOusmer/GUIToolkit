package net.minecraft.server.v1_8_R3;

public abstract class MinecraftServer implements Runnable, ICommandListener, IAsyncTaskHandler, IMojangStatistics {

    MinecraftServer() {
    }

    public static native MinecraftServer getServer();

    public native UserCache getUserCache();
}
