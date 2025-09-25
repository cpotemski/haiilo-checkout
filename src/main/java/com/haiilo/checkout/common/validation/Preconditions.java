package com.haiilo.checkout.common.validation;

import java.util.function.Supplier;

/**
 * Shared precondition helpers to keep validation rules consistent across the code base.
 */
public final class Preconditions {

    private Preconditions() {
    }

    public static <T> T requireNonNull(T value, Supplier<? extends RuntimeException> exceptionSupplier) {
        if (value == null) {
            throw exceptionSupplier.get();
        }
        return value;
    }

    public static String requireHasText(String value, Supplier<? extends RuntimeException> exceptionSupplier) {
        if (value == null || value.isBlank()) {
            throw exceptionSupplier.get();
        }
        return value;
    }

    public static Integer requireGreaterZero(Integer value, Supplier<? extends RuntimeException> exceptionSupplier) {
        if (value == null || value <= 0) {
            throw exceptionSupplier.get();
        }
        return value;
    }
}
