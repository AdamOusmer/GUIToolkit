package com.itsmavey.guitoolkit.bukkit;

import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

interface StackCodec {

    void write(OutputStream out, ItemStack[] stacks) throws IOException;

    ItemStack[] read(InputStream in) throws IOException;
}
