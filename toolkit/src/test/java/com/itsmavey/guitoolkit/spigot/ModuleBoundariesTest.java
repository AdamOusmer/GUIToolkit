package com.itsmavey.guitoolkit.spigot;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Checks that every module's compiled classes depend only on what the architecture allows, by reading the constant
 * pool of each class file under its {@code target/classes}.
 */
public class ModuleBoundariesTest {

    private static final String ROOT_PACKAGE = "com.itsmavey.guitoolkit";
    private static final String BUKKIT_PACKAGE = "com.itsmavey.guitoolkit.bukkit";
    private static final String CONFIG_PACKAGE = "com.itsmavey.guitoolkit.config";
    private static final String ANNOTATION_PACKAGE = "com.itsmavey.guitoolkit.annotation";
    private static final String BUKKIT_STATIC_OWNER = "org.bukkit.Bukkit";

    private static final Set<String> CORE_PACKAGES = setOf(
            ROOT_PACKAGE,
            ROOT_PACKAGE + ".state",
            ROOT_PACKAGE + ".text",
            ROOT_PACKAGE + ".storage",
            ROOT_PACKAGE + ".item",
            ROOT_PACKAGE + ".platform");

    private static final Set<String> CORE_INNER_PACKAGES = setOf(
            ROOT_PACKAGE + ".state",
            ROOT_PACKAGE + ".text",
            ROOT_PACKAGE + ".storage",
            ROOT_PACKAGE + ".item",
            ROOT_PACKAGE + ".platform");

    private static final Set<String> CORE_CONFINED_PACKAGES = setOf(ROOT_PACKAGE + ".state", ROOT_PACKAGE + ".text");

    @Test
    public void coreUsesOnlyJavaBukkitKyoriAndItsOwnPackages() throws IOException {
        for (ClassFile classFile : classesOf("core")) {
            for (String usedPackage : classFile.packages()) {
                if (!isAllowedInCore(usedPackage)) {
                    fail(classFile.name() + " uses " + usedPackage + ", which core may not depend on");
                }
            }
            if (classFile.callsMethodOn(BUKKIT_STATIC_OWNER)) {
                fail(classFile.name() + " calls a method on " + BUKKIT_STATIC_OWNER + "; core must not depend on a live server");
            }
        }
    }

    @Test
    public void coreInnerPackagesStayInsideTheirOwnBoundaries() throws IOException {
        for (ClassFile classFile : classesOf("core")) {
            String owner = packageOf(classFile.name());
            if (!CORE_INNER_PACKAGES.contains(owner)) {
                continue;
            }
            for (String usedPackage : classFile.packages()) {
                if (usedPackage.equals(ROOT_PACKAGE)) {
                    fail(classFile.name() + " uses the main package " + ROOT_PACKAGE + "; " + owner + " may not use it");
                }
                if (CORE_CONFINED_PACKAGES.contains(owner) && CORE_PACKAGES.contains(usedPackage) && !usedPackage.equals(owner)) {
                    fail(classFile.name() + " uses " + usedPackage + "; " + owner + " may use no other core package");
                }
            }
        }
    }

    @Test
    public void bukkitUsesOnlyCoreAndTheBukkitApi() throws IOException {
        for (ClassFile classFile : classesOf("bukkit")) {
            for (String usedPackage : classFile.packages()) {
                if (!isJava(usedPackage) && !isBukkitApi(usedPackage) && !CORE_PACKAGES.contains(usedPackage)
                        && !isOwn(usedPackage, BUKKIT_PACKAGE)) {
                    fail(classFile.name() + " uses " + usedPackage + ", which the bukkit module may not depend on");
                }
            }
        }
    }

    @Test
    public void configUsesOnlyCoreAndTheBukkitApi() throws IOException {
        for (ClassFile classFile : classesOf("config")) {
            for (String usedPackage : classFile.packages()) {
                if (!isJava(usedPackage) && !isBukkitApi(usedPackage) && !isJsonSimple(usedPackage)
                        && !CORE_PACKAGES.contains(usedPackage) && !isOwn(usedPackage, CONFIG_PACKAGE)) {
                    fail(classFile.name() + " uses " + usedPackage + ", which the config module may not depend on");
                }
            }
        }
    }

    @Test
    public void annotationsUseOnlyCoreAndTheBukkitApi() throws IOException {
        for (ClassFile classFile : classesOf("annotations")) {
            for (String usedPackage : classFile.packages()) {
                if (!isJava(usedPackage) && !isBukkitApi(usedPackage) && !CORE_PACKAGES.contains(usedPackage)
                        && !isOwn(usedPackage, ANNOTATION_PACKAGE)) {
                    fail(classFile.name() + " uses " + usedPackage + ", which the annotations module may not depend on");
                }
            }
        }
    }

    @Test
    public void theCheckerAcceptsAFixtureThatKeepsTheRules() throws IOException {
        ClassFile good = readFixture("GoodFixture");

        assertTrue(keepsTheCoreRules(good));
        assertFalse(good.callsMethodOn(BUKKIT_STATIC_OWNER));
    }

    @Test
    public void theCheckerRejectsAFixtureThatBreaksTheRules() throws IOException {
        ClassFile bad = readFixture("BadFixture");

        assertFalse(keepsTheCoreRules(bad));
        assertTrue(bad.callsMethodOn(BUKKIT_STATIC_OWNER));
    }

    private static boolean keepsTheCoreRules(ClassFile classFile) {
        String ownPackage = packageOf(classFile.name());
        for (String usedPackage : classFile.packages()) {
            if (!isAllowedInCore(usedPackage) && !usedPackage.equals(ownPackage)) {
                return false;
            }
        }
        return true;
    }

    private static ClassFile readFixture(String simpleName) throws IOException {
        try (InputStream in = ModuleBoundariesTest.class.getResourceAsStream(simpleName + ".class")) {
            if (in == null) {
                throw new AssertionError("Fixture " + simpleName + " was not compiled");
            }
            return ClassFile.read(in);
        }
    }

    private static List<ClassFile> classesOf(String module) throws IOException {
        Path dir = Paths.get("..", module, "target", "classes");
        if (!Files.isDirectory(dir)) {
            fail("Module '" + module + "' has no compiled classes at " + dir.toAbsolutePath() + "; build it before running this test");
        }
        List<Path> files;
        try (Stream<Path> walked = Files.walk(dir)) {
            files = walked.filter(path -> path.toString().endsWith(".class")).collect(Collectors.toList());
        }
        List<ClassFile> classes = new ArrayList<>(files.size());
        for (Path file : files) {
            try (InputStream in = Files.newInputStream(file)) {
                classes.add(ClassFile.read(in));
            }
        }
        return classes;
    }

    private static boolean isAllowedInCore(String usedPackage) {
        return isJava(usedPackage) || isBukkitApi(usedPackage) || isKyori(usedPackage) || CORE_PACKAGES.contains(usedPackage);
    }

    private static boolean isJava(String usedPackage) {
        return "java".equals(usedPackage) || usedPackage.startsWith("java.");
    }

    private static boolean isBukkitApi(String usedPackage) {
        return ("org.bukkit".equals(usedPackage) || usedPackage.startsWith("org.bukkit."))
                && !"org.bukkit.craftbukkit".equals(usedPackage) && !usedPackage.startsWith("org.bukkit.craftbukkit.");
    }

    private static boolean isKyori(String usedPackage) {
        return "net.kyori".equals(usedPackage) || usedPackage.startsWith("net.kyori.");
    }

    private static boolean isJsonSimple(String usedPackage) {
        return "org.json.simple".equals(usedPackage) || usedPackage.startsWith("org.json.simple.");
    }

    private static boolean isOwn(String usedPackage, String modulePackage) {
        return usedPackage.equals(modulePackage) || usedPackage.startsWith(modulePackage + ".");
    }

    private static String packageOf(String dottedClassName) {
        int dot = dottedClassName.lastIndexOf('.');
        return dot < 0 ? "" : dottedClassName.substring(0, dot);
    }

    private static Set<String> setOf(String... values) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(values)));
    }
}
