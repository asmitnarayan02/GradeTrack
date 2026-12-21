package com.gradetrack.util;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilTest {
    @Test
    void acceptsWholeNumericMarks() {
        assertEquals(90, ValidationUtil.requireWholeMark(JsonParser.parseString("90"), "mathematics"));
    }

    @Test
    void rejectsFractionalMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtil.requireWholeMark(JsonParser.parseString("90.5"), "mathematics"));
    }

    @Test
    void rejectsStringMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtil.requireWholeMark(JsonParser.parseString("\"90\""), "mathematics"));
    }
}
