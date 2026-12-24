package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

final class BukkitStackCodec implements StackCodec {

    @Override
    public void write(OutputStream out, ItemStack[] stacks) throws IOException {
        ObjectOutputStream stream = new BukkitObjectOutputStream(out);
        stream.writeObject(stacks);
        stream.flush();
    }

    @Override
    public ItemStack[] read(InputStream in) throws IOException {
        ObjectInputStream stream = new BukkitObjectInputStream(in);
        try {
            return (ItemStack[]) stream.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Could not read the stored items", e);
        }
    }
}
