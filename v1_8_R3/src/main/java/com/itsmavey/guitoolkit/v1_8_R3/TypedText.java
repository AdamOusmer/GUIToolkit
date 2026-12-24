package com.itsmavey.guitoolkit.v1_8_R3;

/**
 * Removes what a normal client cannot type. The server checks chat messages itself, but not these packets.
 */
final class TypedText {

    private static final String FORBIDDEN = "[\\p{Cntrl}§&&[^\\n]]";

    private TypedText() {
    }

    static String clean(String typed) {
        return typed.replaceAll(FORBIDDEN, "").trim();
    }
}
