package com.itsmavey.guitoolkit.v1_8_R3;

import org.junit.Assume;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class StubsMatchTheServerTest {

    private static final Path STUBS = Paths.get("../v1_8_R3-stubs/target/classes");
    private static final Path SERVER_JAR = Paths.get("../run/spigot.jar");

    private final List<String> mismatches = new ArrayList<>();

    @Test
    public void everyVisibleStubMemberExistsOnTheServer() throws IOException {
        Assume.assumeTrue(Files.isRegularFile(SERVER_JAR));
        List<Path> stubs = stubClasses();
        assertFalse("No stubs in " + STUBS, stubs.isEmpty());
        try (ZipFile server = new ZipFile(SERVER_JAR.toFile())) {
            for (Path stub : stubs) {
                try (InputStream in = Files.newInputStream(stub)) {
                    compare(ClassFile.read(in), server);
                }
            }
        }
        assertEquals(Collections.emptyList(), mismatches);
    }

    private static List<Path> stubClasses() throws IOException {
        try (Stream<Path> files = Files.walk(STUBS)) {
            return files.filter(file -> file.toString().endsWith(".class")).collect(Collectors.toList());
        }
    }

    private void compare(ClassFile stub, ZipFile server) throws IOException {
        ZipEntry entry = server.getEntry(stub.name + ".class");
        if (entry == null) {
            mismatches.add(stub.name + " does not exist");
            return;
        }
        ClassFile real;
        try (InputStream in = server.getInputStream(entry)) {
            real = ClassFile.read(in);
        }
        if (!Objects.equals(stub.superName, real.superName)) {
            mismatches.add(stub.name + " extends " + real.superName + ", not " + stub.superName);
        }
        for (String implemented : stub.interfaces) {
            if (!real.interfaces.contains(implemented)) {
                mismatches.add(stub.name + " does not implement " + implemented);
            }
        }
        compareMembers(stub.name, stub.fields, real.fields);
        compareMembers(stub.name, stub.methods, real.methods);
    }

    private void compareMembers(String owner, List<ClassFile.Member> stubs, List<ClassFile.Member> real) {
        for (ClassFile.Member stub : stubs) {
            if (stub.isVisibleToOtherPackages() && real.stream().noneMatch(stub::isProvidedBy)) {
                mismatches.add(owner + "." + stub + " does not exist or is declared differently");
            }
        }
    }
}
