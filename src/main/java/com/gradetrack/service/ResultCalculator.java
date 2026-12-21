package com.gradetrack.service;

import java.util.List;

public interface ResultCalculator {
    int calculateTotal(List<Integer> marks);
    double calculatePercentage(int total);
    String determineGrade(List<Integer> marks, int total);
    String determinePassFail(List<Integer> marks);
}
