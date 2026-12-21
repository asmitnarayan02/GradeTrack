package com.gradetrack.service;

import com.gradetrack.exception.DuplicateStudentException;
import com.gradetrack.exception.StudentNotFoundException;
import com.gradetrack.model.Student;
import com.gradetrack.repository.StudentRepository;
import com.gradetrack.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentService {
    private final StudentRepository repository;
    private final GradeCalculator calculator;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
        this.calculator = new GradeCalculator();
    }

    public synchronized Student addStudent(String name, String rollNumber, String department, List<Integer> marks)
            throws DuplicateStudentException {
        ValidationUtil.requireText(name, "Name");
        ValidationUtil.requireText(rollNumber, "Roll number");
        ValidationUtil.requireText(department, "Department");
        if (marks == null || marks.size() != 5) throw new IllegalArgumentException("Exactly five subject marks are required");
        for (int i = 0; i < marks.size(); i++) ValidationUtil.requireMark(marks.get(i), "Subject mark");
        if (repository.findByRollNumber(rollNumber) != null) throw new DuplicateStudentException(rollNumber);
        Student student = new Student(name, rollNumber, department, marks);
        int total = calculator.calculateTotal(marks);
        String result = calculator.determinePassFail(marks);
        student.setCalculatedValues(total, calculator.calculatePercentage(total), calculator.determineGrade(marks, total), result);
        repository.save(student);
        return student;
    }

    public List<Student> getAllStudents() { return repository.findAll(); }
    public Student getStudent(String rollNumber) throws StudentNotFoundException {
        Student student = repository.findByRollNumber(rollNumber);
        if (student == null) throw new StudentNotFoundException(rollNumber);
        return student;
    }
    public boolean deleteStudent(String rollNumber) throws StudentNotFoundException {
        if (repository.findByRollNumber(rollNumber) == null) throw new StudentNotFoundException(rollNumber);
        return repository.delete(rollNumber);
    }

    public Map<String, Object> getStatistics() {
        List<Student> students = repository.findAll();
        double average = students.stream().mapToDouble(Student::getPercentage).average().orElse(0.0);
        double highest = students.stream().mapToDouble(Student::getPercentage).max().orElse(0.0);
        long passed = students.stream().filter(s -> "PASS".equals(s.getResult())).count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStudents", students.size());
        stats.put("averagePercentage", round(average));
        stats.put("highestPercentage", round(highest));
        stats.put("passedStudents", passed);
        stats.put("failedStudents", students.size() - passed);
        List<Student> recentStudents = new ArrayList<>(students);
        Collections.reverse(recentStudents);
        stats.put("recentStudents", recentStudents.stream().limit(5).toList());
        return stats;
    }

    private double round(double value) { return Math.round(value * 100.0) / 100.0; }
}
