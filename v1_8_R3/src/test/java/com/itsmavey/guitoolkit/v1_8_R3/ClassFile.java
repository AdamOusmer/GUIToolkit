package com.itsmavey.guitoolkit.v1_8_R3;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

final class ClassFile {

    private static final int PUBLIC = 0x0001;
    private static final int PROTECTED = 0x0004;
    private static final int STATIC = 0x0008;
    private static final int SYNTHETIC = 0x1000;

    final String name;
    final String superName;
    final List<String> interfaces;
    final List<Member> fields;
    final List<Member> methods;

    private ClassFile(String name, String superName, List<String> interfaces, List<Member> fields, List<Member> methods) {
        this.name = name;
        this.superName = superName;
        this.interfaces = interfaces;
        this.fields = fields;
        this.methods = methods;
    }

    static ClassFile read(InputStream rawInput) throws IOException {
        DataInputStream in = new DataInputStream(rawInput);
        in.readInt();
        in.readUnsignedShort();
        in.readUnsignedShort();
        Object[] pool = readConstantPool(in);
        in.readUnsignedShort();
        int thisClass = in.readUnsignedShort();
        int superClass = in.readUnsignedShort();
        String name = className(pool, thisClass);
        String superName = superClass == 0 ? null : className(pool, superClass);
        int interfaceCount = in.readUnsignedShort();
        List<String> interfaces = new ArrayList<>(interfaceCount);
        for (int i = 0; i < interfaceCount; i++) {
            interfaces.add(className(pool, in.readUnsignedShort()));
        }
        List<Member> fields = readMembers(in, pool);
        List<Member> methods = readMembers(in, pool);
        return new ClassFile(name, superName, interfaces, fields, methods);
    }

    private static Object[] readConstantPool(DataInputStream in) throws IOException {
        int count = in.readUnsignedShort();
        Object[] pool = new Object[count];
        int i = 1;
        while (i < count) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1:
                    pool[i] = in.readUTF();
                    break;
                case 7:
                case 8:
                case 16:
                case 19:
                case 20:
                    pool[i] = in.readUnsignedShort();
                    break;
                case 15:
                    in.readUnsignedByte();
                    in.readUnsignedShort();
                    break;
                case 9:
                case 10:
                case 11:
                case 12:
                case 18:
                    in.readUnsignedShort();
                    in.readUnsignedShort();
                    break;
                case 3:
                case 4:
                    in.readInt();
                    break;
                case 5:
                case 6:
                    in.readLong();
                    i++;
                    break;
                default:
                    throw new IOException("Unknown constant pool tag " + tag);
            }
            i++;
        }
        return pool;
    }

    private static String className(Object[] pool, int index) {
        int nameIndex = (Integer) pool[index];
        return (String) pool[nameIndex];
    }

    private static List<Member> readMembers(DataInputStream in, Object[] pool) throws IOException {
        int count = in.readUnsignedShort();
        List<Member> members = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int access = in.readUnsignedShort();
            String name = (String) pool[in.readUnsignedShort()];
            String descriptor = (String) pool[in.readUnsignedShort()];
            int attributeCount = in.readUnsignedShort();
            for (int a = 0; a < attributeCount; a++) {
                in.readUnsignedShort();
                long length = in.readInt() & 0xFFFFFFFFL;
                in.skipBytes((int) length);
            }
            members.add(new Member(name, descriptor, access));
        }
        return members;
    }

    static final class Member {

        private final String name;
        private final String descriptor;
        private final int access;

        private Member(String name, String descriptor, int access) {
            this.name = name;
            this.descriptor = descriptor;
            this.access = access;
        }

        boolean isVisibleToOtherPackages() {
            return (access & (PUBLIC | PROTECTED)) != 0 && (access & SYNTHETIC) == 0;
        }

        boolean isProvidedBy(Member real) {
            boolean visibleEnough = (real.access & PUBLIC) != 0 || (access & PUBLIC) == 0 && (real.access & PROTECTED) != 0;
            return name.equals(real.name)
                    && descriptor.equals(real.descriptor)
                    && (access & STATIC) == (real.access & STATIC)
                    && visibleEnough;
        }

        @Override
        public String toString() {
            return name + descriptor;
        }
    }
}
