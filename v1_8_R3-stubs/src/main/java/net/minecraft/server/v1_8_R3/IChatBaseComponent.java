package net.minecraft.server.v1_8_R3;

import java.util.List;

public interface IChatBaseComponent extends Iterable {

    IChatBaseComponent setChatModifier(ChatModifier modifier);

    ChatModifier getChatModifier();

    IChatBaseComponent a(String text);

    IChatBaseComponent addSibling(IChatBaseComponent sibling);

    String getText();

    String c();

    List a();

    IChatBaseComponent f();

    class ChatSerializer {

        public static native IChatBaseComponent a(String json);
    }
}
