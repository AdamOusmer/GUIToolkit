package io.netty.channel;

public interface ChannelPipeline extends Iterable {

    ChannelPipeline addBefore(String baseName, String name, ChannelHandler handler);

    ChannelHandler remove(String name);
}
