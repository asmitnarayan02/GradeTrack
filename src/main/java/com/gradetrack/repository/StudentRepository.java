package com.gradetrack.repository;

import com.gradetrack.model.Student;
import java.util.List;

public interface StudentRepository {
    List<Student> findAll();
    Student findByRollNumber(String rollNumber);
    void save(Student student);
    boolean delete(String rollNumber);
}
