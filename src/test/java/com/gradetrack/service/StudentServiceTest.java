package com.gradetrack.service;

import com.gradetrack.exception.DuplicateStudentException;
import com.gradetrack.exception.StudentNotFoundException;
import com.gradetrack.model.Student;
import com.gradetrack.repository.CsvStudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {
    @TempDir Path tempDir;

    private StudentService service() {
        return new StudentService(new CsvStudentRepository(tempDir.resolve("students.csv")));
    }

    @Test void rejectsDuplicateRollNumbers() throws Exception {
        StudentService service = service();
        service.addStudent("Aisha", "CS101", "CSE", List.of(80,80,80,80,80));
        assertThrows(DuplicateStudentException.class,
                () -> service.addStudent("Neha", "CS101", "CSE", List.of(70,70,70,70,70)));
    }
    @Test void searchesMissingStudent() {
        assertThrows(StudentNotFoundException.class, () -> service().getStudent("NONE"));
    }
    @Test void deletesStudentRecord() throws Exception {
        StudentService service = service();
        service.addStudent("Aisha", "CS101", "CSE", List.of(80,80,80,80,80));
        assertTrue(service.deleteStudent("CS101"));
        assertEquals(0, service.getAllStudents().size());
    }
    @Test void persistsAndReloadsCsvRecord() throws Exception {
        StudentService first = service();
        first.addStudent("Aisha Khan", "CS101", "Computer Science", List.of(91,88,76,82,79));
        StudentService reloaded = service();
        Student student = reloaded.getStudent("CS101");
        assertEquals("Aisha Khan", student.getName());
        assertEquals(416, student.getTotal());
        assertEquals("B", student.getGrade());
    }
}
