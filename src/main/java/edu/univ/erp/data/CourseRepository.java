package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CourseRepository {

    public CourseRepository() {
        ensureSchema();
    }

    private void ensureSchema() {
        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                java.sql.Statement stmt = conn.createStatement()) {
            try {
                stmt.execute("ALTER TABLE courses ADD COLUMN registration_deadline DATE");
            } catch (Exception ignored) {

            }

            try {
                stmt.execute("ALTER TABLE courses ADD COLUMN drop_deadline DATE");
            } catch (Exception ignored) {

            }

        } catch (Exception e) {
            System.err.println("Warning: Failed to ensure schema for courses: " + e.getMessage());
        }
    }

    public List<Course> findAll() {
        List<Course> courses = new ArrayList<>();
        final String sql = "SELECT code, title, credits, registration_deadline, drop_deadline FROM courses ORDER BY code";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                courses.add(mapRow(resultSet));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch courses", e);
        }

        return courses;
    }

    public Course findByCode(String code) {
        if (isBlank(code))
            return null;
        final String sql = "SELECT code, title, credits, registration_deadline, drop_deadline FROM courses WHERE code = ?";
        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch course: " + code, e);
        }
        return null;
    }

    public void insert(Course course) {
        if (course == null ||
                isBlank(course.getCode()) ||
                isBlank(course.getTitle())) {
            throw new IllegalArgumentException("Course, code, and title must not be null/blank.");
        }

        final String sql = "INSERT INTO courses (code, title, credits, registration_deadline, drop_deadline) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, course.getCode().trim());
            statement.setString(2, course.getTitle().trim());
            statement.setInt(3, course.getCredits());
            statement.setObject(4, course.getRegistrationDeadline());
            statement.setObject(5, course.getDropDeadline());
            statement.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to insert course: " + course.getCode(), e);
        }
    }

    public void update(Course course) {
        if (course == null || isBlank(course.getCode())) {
            throw new IllegalArgumentException("Course and course code are required for update.");
        }

        final String sql = "UPDATE courses SET title = ?, credits = ?, registration_deadline = ?, drop_deadline = ? WHERE code = ?";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, course.getTitle());
            statement.setInt(2, course.getCredits());
            statement.setObject(3, course.getRegistrationDeadline());
            statement.setObject(4, course.getDropDeadline());
            statement.setString(5, course.getCode());

            int affected = statement.executeUpdate();
            if (affected == 0) {
                throw new RuntimeException("Course not found or unchanged: " + course.getCode());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update course: " + course.getCode(), e);
        }
    }

    public void deleteByCode(String code) {
        if (isBlank(code)) {
            throw new IllegalArgumentException("Course code is required for deletion.");
        }

        final String sql = "DELETE FROM courses WHERE code = ?";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, code.trim());
            int affected = statement.executeUpdate();

            if (affected == 0) {
                throw new RuntimeException("Course not found for deletion: " + code);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to delete course " + code + " (Check if sections exist).", e);
        }
    }

    private Course mapRow(ResultSet rs) throws Exception {
        Course c = new Course();
        c.setCode(rs.getString("code"));
        c.setTitle(rs.getString("title"));
        c.setCredits(rs.getInt("credits"));
        java.sql.Date regDate = rs.getDate("registration_deadline");
        if (regDate != null)
            c.setRegistrationDeadline(regDate.toLocalDate());
        java.sql.Date dropDate = rs.getDate("drop_deadline");
        if (dropDate != null)
            c.setDropDeadline(dropDate.toLocalDate());
        return c;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
