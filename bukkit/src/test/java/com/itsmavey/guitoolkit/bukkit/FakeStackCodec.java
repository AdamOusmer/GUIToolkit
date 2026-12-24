package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Encodes plain material and amount, with no meta, so the byte layout can be tested without a real server.
 */
final class FakeStackCodec implements StackCodec {

    static final Material POISONED = Material.BEDROCK;

    @Override
    public void write(OutputStream out, ItemStack[] stacks) throws IOException {
        DataOutputStream data = new DataOutputStream(out);
        data.writeInt(stacks.length);
        for (ItemStack stack : stacks) {
            data.writeBoolean(stack != null);
            if (stack != null) {
                if (stack.getType() == POISONED) {
                    throw new IOException("a stack refused to be written");
                }
                data.writeUTF(stack.getType().name());
                data.writeInt(stack.getAmount());
            }
        }
        data.flush();
    }

    @Override
    public ItemStack[] read(InputStream in) throws IOException {
        DataInputStream data = new DataInputStream(in);
        int length = data.readInt();
        ItemStack[] stacks = new ItemStack[length];
        for (int slot = 0; slot < length; slot++) {
            if (data.readBoolean()) {
                stacks[slot] = new ItemStack(Material.valueOf(data.readUTF()), data.readInt());
            }
        }
        return stacks;
    }
}
