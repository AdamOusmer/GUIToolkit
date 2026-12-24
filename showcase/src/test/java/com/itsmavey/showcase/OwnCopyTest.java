package com.itsmavey.showcase;

import com.itsmavey.guitoolkit.Menus;
import org.junit.Assume;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

public class OwnCopyTest {

    private static final List<String> ORIGINAL_PACKAGES = Arrays.asList(
            "com/itsmavey/guitoolkit", "com.itsmavey.guitoolkit", "net/kyori", "net.kyori");

    @Test
    public void aShadedPluginNeverReachesAnotherCopyOfTheToolkit() throws IOException, URISyntaxException {
        Class<?> copy = copyInsideTheDemo();
        assertNotSame(Menus.class, copy);

        List<String> leaks = new ArrayList<>();
        try (ZipFile demo = new ZipFile(copy.getProtectionDomain().getCodeSource().getLocation().toURI().getPath())) {
            for (ZipEntry entry : Collections.list(demo.entries())) {
                if (entry.getName().endsWith(".class") && ORIGINAL_PACKAGES.stream().anyMatch(contentOf(demo, entry)::contains)) {
                    leaks.add(entry.getName());
                }
            }
        }

        assertEquals(Collections.emptyList(), leaks);
    }

    private static Class<?> copyInsideTheDemo() {
        try {
            return Class.forName("com.itsmavey.guidemo.libs.guitoolkit.Menus");
        } catch (ClassNotFoundException e) {
            Assume.assumeNoException(e);
            throw new AssertionError(e);
        }
    }

    private static String contentOf(ZipFile jar, ZipEntry entry) throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        try (InputStream in = jar.getInputStream(entry)) {
            byte[] buffer = new byte[8192];
            for (int read = in.read(buffer); read != -1; read = in.read(buffer)) {
                content.write(buffer, 0, read);
            }
        }
        return new String(content.toByteArray(), StandardCharsets.ISO_8859_1);
    }
}
