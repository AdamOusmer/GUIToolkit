package com.itsmavey.guitoolkit.testing;

public final class Expect {

    private Expect() {
    }

    public static RuntimeException expectFailure(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException failure) {
            if (type.isInstance(failure)) {
                return failure;
            }
            throw failure;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
