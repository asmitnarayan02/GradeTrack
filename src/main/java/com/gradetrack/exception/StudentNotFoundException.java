package com.gradetrack.exception;

public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String rollNumber) {
        super("Student not found: " + rollNumber);
    }
}
