package edu.univ.erp.data;

import edu.univ.erp.domain.Instructor;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstructorRepository {

    private Instructor mapRow(ResultSet rs) throws SQLException {
        Instructor instructor = new Instructor();
        instructor.setInstructorId(rs.getLong("instructor_id"));
        instructor.setUserId(rs.getLong("user_id"));
        instructor.setDepartment(rs.getString("department"));
        return instructor;
    }

    public Instructor findByUserId(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }

        final String sql =
                "SELECT instructor_id, user_id, department " +
                        "FROM instructors WHERE user_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to find instructor by userId: " + userId, e);
        }

        return null;
    }

    public List<Instructor> findAll() {
        List<Instructor> instructors = new ArrayList<>();

        final String sql =
                "SELECT instructor_id, user_id, department " +
                        "FROM instructors ORDER BY instructor_id";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                instructors.add(mapRow(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all instructors", e);
        }

        return instructors;
    }

    public void insert(Instructor instructor) {
        if (instructor == null) {
            throw new IllegalArgumentException("Instructor must not be null.");
        }

        final String sql =
                "INSERT INTO instructors (user_id, department) " +
                        "VALUES (?, ?)";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, instructor.getUserId());
            ps.setString(2, instructor.getDepartment());

            ps.executeUpdate();

            try (ResultSet generated = ps.getGeneratedKeys()) {
                if (generated.next()) {
                    instructor.setInstructorId(generated.getLong(1));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to insert instructor for userId=" + instructor.getUserId(), e);
        }
    }

    public void update(Instructor instructor) {
        if (instructor == null || instructor.getInstructorId() <= 0) {
            throw new IllegalArgumentException("Valid instructor ID is required for update.");
        }

        final String sql =
                "UPDATE instructors SET department = ? WHERE instructor_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, instructor.getDepartment());
            ps.setLong(2, instructor.getInstructorId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RuntimeException("Instructor not found for update: " + instructor.getInstructorId());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update instructor: " + instructor.getInstructorId(), e);
        }
    }

}
