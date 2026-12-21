package com.gradetrack.repository;

import com.gradetrack.model.Student;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvStudentRepository implements StudentRepository {
    private final Path file;

    public CsvStudentRepository(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    public synchronized void initialize() throws IOException {
        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        if (!Files.exists(file)) {
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                writer.write("name,rollNumber,department,mathematics,javaProgramming,databaseManagementSystems,computerNetworks,operatingSystems,total,percentage,grade,result");
                writer.newLine();
            }
        }
    }

    @Override
    public synchronized List<Student> findAll() {
        Map<String, Student> students = new LinkedHashMap<>();
        try {
            initialize();
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                List<List<String>> records = parseCsvRecords(reader);
                for (int row = 1; row < records.size(); row++) {
                    List<String> fields = records.get(row);
                    if (fields.size() == 1 && fields.get(0).trim().isEmpty()) continue;
                    try {
                        if (fields.size() != 12) throw new IllegalArgumentException("Incomplete CSV record");
                        List<Integer> marks = new ArrayList<>();
                        for (int i = 3; i <= 7; i++) marks.add(Integer.parseInt(fields.get(i)));
                        Student student = new Student(fields.get(0), fields.get(1), fields.get(2), marks);
                        int total = Integer.parseInt(fields.get(8));
                        double percentage = Double.parseDouble(fields.get(9));
                        student.setCalculatedValues(total, percentage, fields.get(10), fields.get(11));
                        students.putIfAbsent(student.getRollNumber(), student);
                    } catch (Exception e) {
                        throw new CorruptCsvRecordException("A corrupted record was found in the student data file", e);
                    }
                }
            }
        } catch (CorruptCsvRecordException e) {
            throw e;
        } catch (IOException e) {
            throw new RuntimeException("Unable to read the student data file", e);
        }
        return new ArrayList<>(students.values());
    }

    @Override
    public synchronized Student findByRollNumber(String rollNumber) {
        return findAll().stream()
                .filter(student -> student.getRollNumber().equalsIgnoreCase(rollNumber.trim()))
                .findFirst().orElse(null);
    }

    @Override
    public synchronized void save(Student student) {
        List<Student> students = findAll();
        if (students.stream().anyMatch(s -> s.getRollNumber().equalsIgnoreCase(student.getRollNumber())))
            throw new IllegalArgumentException("Duplicate roll number: " + student.getRollNumber());
        students.add(student);
        writeAll(students);
    }

    @Override
    public synchronized boolean delete(String rollNumber) {
        List<Student> students = findAll();
        boolean removed = students.removeIf(s -> s.getRollNumber().equalsIgnoreCase(rollNumber.trim()));
        if (removed) writeAll(students);
        return removed;
    }

    private void writeAll(List<Student> students) {
        try {
            initialize();
            Path temp = Files.createTempFile(file.getParent(), "students-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write("name,rollNumber,department,mathematics,javaProgramming,databaseManagementSystems,computerNetworks,operatingSystems,total,percentage,grade,result");
                writer.newLine();
                for (Student student : students) {
                    List<String> fields = new ArrayList<>();
                    fields.add(student.getName());
                    fields.add(student.getRollNumber());
                    fields.add(student.getDepartment());
                    student.getMarks().forEach(mark -> fields.add(String.valueOf(mark)));
                    fields.add(String.valueOf(student.getTotal()));
                    fields.add(String.format(java.util.Locale.ROOT, "%.2f", student.getPercentage()));
                    fields.add(student.getGrade());
                    fields.add(student.getResult());
                    writer.write(toCsvLine(fields));
                    writer.newLine();
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to update the student data file", e);
        }
    }

    private static String toCsvLine(List<String> fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) line.append(',');
            String value = fields.get(i) == null ? "" : fields.get(i);
            line.append('"').append(value.replace("\"", "\"\"")).append('"');
        }
        return line.toString();
    }

    private static List<List<String>> parseCsvRecords(Reader source) throws IOException {
        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        try (PushbackReader reader = new PushbackReader(source, 1)) {
            int current;
            while ((current = reader.read()) != -1) {
                char ch = (char) current;
                if (quoted && ch == '"') {
                    int next = reader.read();
                    if (next == '"') value.append('"');
                    else {
                        quoted = false;
                        if (next != -1) reader.unread(next);
                    }
                } else if (ch == '"') {
                    quoted = !quoted;
                } else if (ch == ',' && !quoted) {
                    fields.add(value.toString());
                    value.setLength(0);
                } else if ((ch == '\n' || ch == '\r') && !quoted) {
                    if (ch == '\r') {
                        int next = reader.read();
                        if (next != '\n' && next != -1) reader.unread(next);
                    }
                    fields.add(value.toString());
                    records.add(fields);
                    fields = new ArrayList<>();
                    value.setLength(0);
                } else {
                    value.append(ch);
                }
            }
        }
        if (quoted) throw new IOException("Unclosed quoted field in student data file");
        if (!fields.isEmpty() || value.length() > 0) {
            fields.add(value.toString());
            records.add(fields);
        }
        return records;
    }

    public static class CorruptCsvRecordException extends RuntimeException {
        public CorruptCsvRecordException(String message, Throwable cause) { super(message, cause); }
    }
}
