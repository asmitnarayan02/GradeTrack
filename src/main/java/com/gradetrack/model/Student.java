package com.gradetrack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student extends Person {
    private String rollNumber;
    private String department;
    private final List<Integer> marks;
    private int total;
    private double percentage;
    private String grade;
    private String result;

    public Student(String name, String rollNumber, String department, List<Integer> marks) {
        super(name);
        setRollNumber(rollNumber);
        setDepartment(department);
        if (marks == null || marks.size() != 5) throw new IllegalArgumentException("Exactly five subject marks are required");
        this.marks = new ArrayList<>(marks);
        for (Integer mark : this.marks) validateMark(mark);
    }

    public static void validateMark(Integer mark) {
        if (mark == null) throw new IllegalArgumentException("Marks cannot be null");
        if (mark < 0) throw new IllegalArgumentException("Marks cannot be negative");
        if (mark > 100) throw new IllegalArgumentException("Marks cannot be greater than 100");
    }

    public void setRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) throw new IllegalArgumentException("Roll number is required");
        this.rollNumber = rollNumber.trim();
    }
    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) throw new IllegalArgumentException("Department is required");
        this.department = department.trim();
    }
    public String getRollNumber() { return rollNumber; }
    public String getDepartment() { return department; }
    public List<Integer> getMarks() { return Collections.unmodifiableList(marks); }
    public int getTotal() { return total; }
    public double getPercentage() { return percentage; }
    public String getGrade() { return grade; }
    public String getResult() { return result; }
    public void setCalculatedValues(int total, double percentage, String grade, String result) {
        this.total = total;
        this.percentage = percentage;
        this.grade = grade;
        this.result = result;
    }
    @Override
    public String getSummary() {
        return getName() + " (" + rollNumber + ") - " + grade + " - " + result;
    }
}
