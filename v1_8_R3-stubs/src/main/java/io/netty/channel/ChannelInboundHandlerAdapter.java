package io.netty.channel;

public class ChannelInboundHandlerAdapter extends ChannelHandlerAdapter {

    public ChannelInboundHandlerAdapter() {
        super();
    }

    public native void channelRead(ChannelHandlerContext ctx, Object message) throws Exception;
}
