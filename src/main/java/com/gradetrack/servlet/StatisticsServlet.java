package com.gradetrack.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.gradetrack.repository.CsvStudentRepository;
import com.gradetrack.service.StudentService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Path;

@WebServlet("/api/statistics")
public class StatisticsServlet extends HttpServlet {
    private StudentService service;

    @Override
    public void init() {
        String configured = System.getProperty("gradetrack.data.dir");
        if (configured == null || configured.isBlank()) configured = System.getenv("GRADETRACK_DATA_DIR");
        if (configured == null || configured.isBlank()) configured = System.getProperty("java.io.tmpdir") + "/GradeTrack/data";
        service = new StudentService(new CsvStudentRepository(Path.of(configured).resolve("students.csv")));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            response.setStatus(200);
            response.getWriter().write(new Gson().toJson(service.getStatistics()));
        } catch (RuntimeException e) {
            response.setStatus(500);
            JsonObject error = new JsonObject();
            error.addProperty("error", "Unable to load statistics");
            response.getWriter().write(error.toString());
        }
    }
}
