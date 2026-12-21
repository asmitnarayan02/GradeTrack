package com.gradetrack.util;

import com.google.gson.JsonElement;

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

    public static int requireWholeMark(JsonElement value, String fieldName) {
        if (value == null || value.isJsonNull()) throw new IllegalArgumentException(fieldName + " is required");
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        try {
            return value.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        }
    }
}
