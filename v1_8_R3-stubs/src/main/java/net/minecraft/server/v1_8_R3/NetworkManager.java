package net.minecraft.server.v1_8_R3;

import io.netty.channel.Channel;
import io.netty.channel.SimpleChannelInboundHandler;

public abstract class NetworkManager extends SimpleChannelInboundHandler {

    public Channel channel;

    NetworkManager() {
    }
}
