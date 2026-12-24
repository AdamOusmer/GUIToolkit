package com.itsmavey.guitoolkit.spigot;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads only the constant pool of a compiled class: its own name, the packages its class names and descriptors refer
 * to, and the classes it calls a method on.
 */
final class ClassFile {

    private static final int MAGIC = 0xCAFEBABE;
    private static final Pattern EMBEDDED_CLASS = Pattern.compile("L([A-Za-z0-9_/$]+);");

    private static final int CONSTANT_UTF8 = 1;
    private static final int CONSTANT_INTEGER = 3;
    private static final int CONSTANT_FLOAT = 4;
    private static final int CONSTANT_LONG = 5;
    private static final int CONSTANT_DOUBLE = 6;
    private static final int CONSTANT_CLASS = 7;
    private static final int CONSTANT_STRING = 8;
    private static final int CONSTANT_FIELDREF = 9;
    private static final int CONSTANT_METHODREF = 10;
    private static final int CONSTANT_INTERFACE_METHODREF = 11;
    private static final int CONSTANT_NAME_AND_TYPE = 12;
    private static final int CONSTANT_METHOD_HANDLE = 15;
    private static final int CONSTANT_METHOD_TYPE = 16;
    private static final int CONSTANT_INVOKE_DYNAMIC = 18;

    private final String name;
    private final Set<String> packages;
    private final Set<String> methodOwners;

    private ClassFile(String name, Set<String> packages, Set<String> methodOwners) {
        this.name = name;
        this.packages = packages;
        this.methodOwners = methodOwners;
    }

    static ClassFile read(InputStream input) throws IOException {
        DataInputStream in = new DataInputStream(input);
        if (in.readInt() != MAGIC) {
            throw new IOException("Not a class file");
        }
        in.readUnsignedShort();
        in.readUnsignedShort();
        int count = in.readUnsignedShort();
        Object[] entries = new Object[count];
        int[] tags = new int[count];
        for (int index = 1; index < count; index++) {
            int tag = in.readUnsignedByte();
            tags[index] = tag;
            switch (tag) {
                case CONSTANT_UTF8:
                    entries[index] = in.readUTF();
                    break;
                case CONSTANT_INTEGER:
                case CONSTANT_FLOAT:
                    in.readInt();
                    break;
                case CONSTANT_LONG:
                case CONSTANT_DOUBLE:
                    in.readLong();
                    index++;
                    break;
                case CONSTANT_CLASS:
                case CONSTANT_STRING:
                case CONSTANT_METHOD_TYPE:
                    entries[index] = in.readUnsignedShort();
                    break;
                case CONSTANT_FIELDREF:
                case CONSTANT_METHODREF:
                case CONSTANT_INTERFACE_METHODREF:
                case CONSTANT_NAME_AND_TYPE:
                case CONSTANT_INVOKE_DYNAMIC:
                    entries[index] = new int[]{in.readUnsignedShort(), in.readUnsignedShort()};
                    break;
                case CONSTANT_METHOD_HANDLE:
                    in.readUnsignedByte();
                    in.readUnsignedShort();
                    break;
                default:
                    throw new IOException("Unknown constant pool tag " + tag);
            }
        }

        Set<String> packages = new HashSet<>();
        Set<String> methodOwners = new HashSet<>();
        for (int index = 1; index < count; index++) {
            if (tags[index] == CONSTANT_CLASS) {
                addPackageOf(packages, utf8(entries, (Integer) entries[index]));
            } else if (tags[index] == CONSTANT_UTF8) {
                addDescriptorPackages(packages, (String) entries[index]);
            } else if (tags[index] == CONSTANT_METHODREF || tags[index] == CONSTANT_INTERFACE_METHODREF) {
                addMethodOwner(methodOwners, entries, (int[]) entries[index]);
            }
        }

        in.readUnsignedShort();
        int thisClassIndex = in.readUnsignedShort();
        String internalName = utf8(entries, (Integer) entries[thisClassIndex]);
        return new ClassFile(internalName.replace('/', '.'), packages, methodOwners);
    }

    String name() {
        return name;
    }

    Set<String> packages() {
        return packages;
    }

    /**
     * True when this class refers, in its constant pool, to a method (not a constructor) declared on the given class.
     */
    boolean callsMethodOn(String ownerDottedName) {
        return methodOwners.contains(ownerDottedName);
    }

    private static void addMethodOwner(Set<String> methodOwners, Object[] entries, int[] methodRef) {
        String owner = utf8(entries, (Integer) entries[methodRef[0]]);
        int[] nameAndType = (int[]) entries[methodRef[1]];
        String methodName = utf8(entries, nameAndType[0]);
        if (!"<init>".equals(methodName) && !"<clinit>".equals(methodName)) {
            methodOwners.add(owner.replace('/', '.'));
        }
    }

    private static void addDescriptorPackages(Set<String> packages, String descriptor) {
        Matcher matcher = EMBEDDED_CLASS.matcher(descriptor);
        while (matcher.find()) {
            addPackageOf(packages, matcher.group(1));
        }
    }

    private static void addPackageOf(Set<String> packages, String internalClassName) {
        String className = classNameOf(internalClassName);
        if (className == null) {
            return;
        }
        int slash = className.lastIndexOf('/');
        if (slash >= 0) {
            packages.add(className.substring(0, slash).replace('/', '.'));
        }
    }

    private static String classNameOf(String descriptor) {
        String name = descriptor;
        while (name.startsWith("[")) {
            name = name.substring(1);
        }
        if (name.isEmpty() || name.length() == 1) {
            return null;
        }
        if (name.charAt(0) == 'L' && name.endsWith(";")) {
            return name.substring(1, name.length() - 1);
        }
        return name;
    }

    private static String utf8(Object[] entries, int index) {
        return (String) entries[index];
    }
}
