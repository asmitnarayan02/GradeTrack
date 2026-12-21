package com.gradetrack.exception;

public class DuplicateStudentException extends Exception {
    public DuplicateStudentException(String rollNumber) {
        super("A student with roll number " + rollNumber + " already exists");
    }
}
