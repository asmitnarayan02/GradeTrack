package com.gradetrack.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {
    private final GradeCalculator calculator = new GradeCalculator();

    @Test void calculatesTotal() {
        assertEquals(400, calculator.calculateTotal(List.of(80,80,80,80,80)));
    }
    @Test void calculatesPercentage() {
        assertEquals(80.0, calculator.calculatePercentage(400));
    }
    @Test void gradeABoundary() { assertEquals("A", calculator.determineGrade(List.of(90,90,90,90,90), 450)); }
    @Test void gradeBBoundary() { assertEquals("B", calculator.determineGrade(List.of(75,75,75,75,75), 375)); }
    @Test void gradeCBoundary() { assertEquals("C", calculator.determineGrade(List.of(60,60,60,60,60), 300)); }
    @Test void gradeDBoundary() { assertEquals("D", calculator.determineGrade(List.of(40,40,40,40,40), 200)); }
    @Test void gradeFBoundary() { assertEquals("F", calculator.determineGrade(List.of(39,40,40,40,40), 199)); }
    @Test void passesAllSubjects() { assertEquals("PASS", calculator.determinePassFail(List.of(40,40,40,40,40))); }
    @Test void failsOneSubject() { assertEquals("FAIL", calculator.determinePassFail(List.of(40,39,80,80,80))); }
    @Test void failedSubjectOverridesGrade() { assertEquals("F", calculator.determineGrade(List.of(100,100,100,100,39), 439)); }
    @Test void rejectsNegativeMarks() {
        assertThrows(IllegalArgumentException.class, () -> com.gradetrack.model.Student.validateMark(-1));
    }
    @Test void rejectsMarksOver100() {
        assertThrows(IllegalArgumentException.class, () -> com.gradetrack.model.Student.validateMark(101));
    }
}
