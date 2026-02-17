package edu.univ.erp.data;

import edu.univ.erp.domain.Student;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getLong("student_id"));
        s.setUserId(rs.getLong("user_id"));
        s.setRollNo(rs.getString("roll_no"));
        s.setProgram(rs.getString("program"));
        s.setYear(rs.getInt("year"));
        return s;
    }

    public Student findByUserId(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }

        final String sql =
                "SELECT student_id, user_id, roll_no, program, year " +
                        "FROM students WHERE user_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to find student by userId: " + userId, e);
        }

        return null;
    }

    public void insert(Student s) {
        if (s == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }

        final String sql =
                "INSERT INTO students (user_id, roll_no, program, year) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, s.getUserId());
            ps.setString(2, s.getRollNo());
            ps.setString(3, s.getProgram());
            ps.setInt(4, s.getYear());

            ps.executeUpdate();

            try (ResultSet generated = ps.getGeneratedKeys()) {
                if (generated.next()) {
                    s.setStudentId(generated.getLong(1));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to insert student for userId=" + s.getUserId(), e);
        }
    }

    public void update(Student s) {
        if (s == null || s.getStudentId() <= 0) {
            throw new IllegalArgumentException("Valid student ID is required for update.");
        }

        final String sql =
                "UPDATE students SET roll_no=?, program=?, year=? WHERE student_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getProgram());
            ps.setInt(3, s.getYear());
            ps.setLong(4, s.getStudentId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RuntimeException("Student not found for update: " + s.getStudentId());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update student: " + s.getStudentId(), e);
        }
    }

}
