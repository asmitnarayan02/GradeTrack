package com.gradetrack.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.gradetrack.exception.DuplicateStudentException;
import com.gradetrack.exception.StudentNotFoundException;
import com.gradetrack.model.Student;
import com.gradetrack.repository.CsvStudentRepository;
import com.gradetrack.service.StudentService;
import com.gradetrack.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/api/students/*")
public class StudentServlet extends HttpServlet {
    private StudentService service;

    @Override
    public void init() {
        String configured = System.getProperty("gradetrack.data.dir");
        if (configured == null || configured.isBlank()) configured = System.getenv("GRADETRACK_DATA_DIR");
        if (configured == null || configured.isBlank()) {
            configured = System.getProperty("java.io.tmpdir") + "/GradeTrack/data";
        }
        Path file = Path.of(configured).resolve("students.csv");
        service = new StudentService(new CsvStudentRepository(file));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String rollNumber = getRollNumber(request);
        try {
            if (rollNumber != null) {
                Student student = service.getStudent(rollNumber);
                sendJson(response, 200, studentToJson(student).toString());
            } else {
                JsonArray array = new JsonArray();
                service.getAllStudents().forEach(student -> array.add(studentToJson(student)));
                sendJson(response, 200, array.toString());
            }
        } catch (StudentNotFoundException e) {
            sendError(response, 404, e.getMessage());
        } catch (RuntimeException e) {
            sendError(response, 500, "Unable to access student data");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            JsonElement parsedBody = JsonParser.parseReader(readBody(request));
            if (!parsedBody.isJsonObject()) throw new IllegalArgumentException("Request body must be a JSON object");
            JsonObject body = parsedBody.getAsJsonObject();
            String name = getRequiredString(body, "name");
            String rollNumber = getRequiredString(body, "rollNumber");
            String department = getRequiredString(body, "department");
            List<Integer> marks = new ArrayList<>();
            String[] fields = {"mathematics", "javaProgramming", "databaseManagementSystems",
                    "computerNetworks", "operatingSystems"};
            for (String field : fields) {
                marks.add(ValidationUtil.requireWholeMark(body.get(field), field));
            }
            Student student = service.addStudent(name, rollNumber, department, marks);
            sendJson(response, 201, studentToJson(student).toString());
        } catch (DuplicateStudentException e) {
            sendError(response, 409, e.getMessage());
        } catch (com.google.gson.JsonParseException e) {
            sendError(response, 400, "Request body must be valid JSON");
        } catch (IllegalArgumentException e) {
            sendError(response, 400, e.getMessage());
        } catch (RuntimeException e) {
            sendError(response, 500, "Unable to save student data");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String rollNumber = getRollNumber(request);
        if (rollNumber == null) {
            sendError(response, 400, "Roll number is required");
            return;
        }
        try {
            service.deleteStudent(rollNumber);
            JsonObject result = new JsonObject();
            result.addProperty("message", "Student deleted successfully");
            sendJson(response, 200, result.toString());
        } catch (StudentNotFoundException e) {
            sendError(response, 404, e.getMessage());
        } catch (RuntimeException e) {
            sendError(response, 500, "Unable to delete student");
        }
    }

    private static String getRequiredString(JsonObject body, String field) {
        if (!body.has(field) || body.get(field).isJsonNull()) throw new IllegalArgumentException(field + " is required");
        String value = body.get(field).getAsString().trim();
        if (value.isEmpty()) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    private String getRollNumber(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) return null;
        return java.net.URLDecoder.decode(path.substring(1), java.nio.charset.StandardCharsets.UTF_8);
    }

    private static BufferedReader readBody(HttpServletRequest request) throws IOException {
        return request.getReader();
    }

    private static JsonObject studentToJson(Student student) {
        JsonObject json = new JsonObject();
        json.addProperty("name", student.getName());
        json.addProperty("rollNumber", student.getRollNumber());
        json.addProperty("department", student.getDepartment());
        List<Integer> marks = student.getMarks();
        String[] fields = {"mathematics", "javaProgramming", "databaseManagementSystems",
                "computerNetworks", "operatingSystems"};
        for (int i = 0; i < fields.length; i++) json.addProperty(fields[i], marks.get(i));
        json.addProperty("total", student.getTotal());
        json.addProperty("percentage", student.getPercentage());
        json.addProperty("grade", student.getGrade());
        json.addProperty("result", student.getResult());
        return json;
    }

    private static void sendJson(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    private static void sendError(HttpServletResponse response, int status, String message) throws IOException {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        sendJson(response, status, error.toString());
    }
}
