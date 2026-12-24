package net.minecraft.server.v1_8_R3;

public class PlayerConnection {

    public NetworkManager networkManager;

    PlayerConnection() {
    }

    public native void sendPacket(Packet packet);
}
