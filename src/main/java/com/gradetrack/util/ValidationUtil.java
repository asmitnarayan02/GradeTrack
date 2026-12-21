package com.gradetrack.util;

public final class ValidationUtil {
    private ValidationUtil() {}

    public static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(fieldName + " is required");
    }

    public static void requireMark(Number value, String fieldName) {
        if (value == null) throw new IllegalArgumentException(fieldName + " is required");
        int mark = value.intValue();
        if (mark < 0) throw new IllegalArgumentException(fieldName + " cannot be negative");
        if (mark > 100) throw new IllegalArgumentException(fieldName + " cannot be greater than 100");
    }
}
