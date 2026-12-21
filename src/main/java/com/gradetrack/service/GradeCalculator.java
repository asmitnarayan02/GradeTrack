package com.gradetrack.service;

import java.util.List;

public class GradeCalculator implements ResultCalculator {
    @Override
    public int calculateTotal(List<Integer> marks) {
        if (marks == null) throw new IllegalArgumentException("Marks are required");
        return marks.stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public double calculatePercentage(int total) {
        if (total < 0 || total > 500) throw new IllegalArgumentException("Invalid total marks");
        return total / 5.0;
    }

    @Override
    public String determinePassFail(List<Integer> marks) {
        if (marks == null) throw new IllegalArgumentException("Marks are required");
        boolean passed = marks.stream().allMatch(mark -> mark >= 40);
        return passed ? "PASS" : "FAIL";
    }

    @Override
    public String determineGrade(List<Integer> marks, int total) {
        if ("FAIL".equals(determinePassFail(marks))) return "F";
        double percentage = calculatePercentage(total);
        if (percentage >= 90) return "A";
        if (percentage >= 75) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 40) return "D";
        return "F";
    }
}
