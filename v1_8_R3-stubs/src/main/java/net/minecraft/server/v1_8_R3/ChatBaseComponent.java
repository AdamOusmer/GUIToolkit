package net.minecraft.server.v1_8_R3;

import java.util.Iterator;
import java.util.List;

public abstract class ChatBaseComponent implements IChatBaseComponent {

    public ChatBaseComponent() {
    }

    public native IChatBaseComponent addSibling(IChatBaseComponent sibling);

    public native List a();

    public native IChatBaseComponent a(String text);

    public native IChatBaseComponent setChatModifier(ChatModifier modifier);

    public native ChatModifier getChatModifier();

    public native Iterator iterator();

    public native String c();
}
