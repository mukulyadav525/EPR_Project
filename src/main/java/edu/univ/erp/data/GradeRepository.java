package edu.univ.erp.data;

import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.SectionStats;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeRepository {

    public void upsertComponent(long enrollmentId, String component, double score) {
        if (enrollmentId <= 0) {
            throw new IllegalArgumentException("enrollmentId must be positive.");
        }
        if (component == null || component.isBlank()) {
            throw new IllegalArgumentException("component must not be empty.");
        }

        final String upsertSql = "INSERT INTO grades (enrollment_id, component, score) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE score = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(upsertSql)) {

            ps.setLong(1, enrollmentId);
            ps.setString(2, component);
            ps.setDouble(3, score);
            ps.setDouble(4, score);
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to upsert grade component for enrollmentId=" +
                    enrollmentId + ", component=" + component, e);
        }
    }

    public List<Grade> findByEnrollment(long enrollmentId) {
        List<Grade> list = new ArrayList<>();
        if (enrollmentId <= 0) {
            return list;
        }

        final String sql = "SELECT grade_id, enrollment_id, component, score, final_grade " +
                "FROM grades WHERE enrollment_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, enrollmentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grade g = new Grade();
                    g.setGradeId(rs.getLong("grade_id"));
                    g.setEnrollmentId(rs.getLong("enrollment_id"));
                    g.setComponent(rs.getString("component"));
                    g.setScore(rs.getDouble("score"));
                    g.setFinalGrade((Double) rs.getObject("final_grade"));
                    list.add(g);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch grades for enrollmentId=" + enrollmentId, e);
        }

        return list;
    }

    public void setFinalGrade(long enrollmentId, double finalGrade) {
        if (enrollmentId <= 0) {
            throw new IllegalArgumentException("enrollmentId must be positive.");
        }

        final String updateSql = "UPDATE grades SET final_grade = ? WHERE enrollment_id = ?";
        final String insertSql = "INSERT INTO grades (enrollment_id, component, final_grade) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DbConnectionPool.erpDataSource().getConnection();
            conn.setAutoCommit(false);

            int rowsAffected;
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setDouble(1, finalGrade);
                psUpdate.setLong(2, enrollmentId);
                rowsAffected = psUpdate.executeUpdate();
            }

            if (rowsAffected == 0) {
                try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                    psInsert.setLong(1, enrollmentId);
                    psInsert.setString(2, "FINAL_GRADE_ONLY");
                    psInsert.setDouble(3, finalGrade);
                    psInsert.executeUpdate();
                }
            }

            conn.commit();

        } catch (Exception e) {
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException("Failed to set final grade for enrollmentId=" + enrollmentId, e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public SectionStats getSectionStats(String sectionId) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("sectionId must not be blank.");
        }

        final String sql = "SELECT g.final_grade " +
                "FROM grades g " +
                "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                "WHERE e.section_id = ? AND g.final_grade IS NOT NULL";

        final String countSql = "SELECT COUNT(*) FROM enrollments WHERE section_id = ?";
        int totalEnrolled = 0;

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(countSql)) {
            ps.setString(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalEnrolled = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to count enrollments for sectionId=" + sectionId, e);
        }

        double sum = 0.0;
        int count = 0;

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sectionId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String fgStr = rs.getString("final_grade");
                    if (fgStr == null) {
                        continue;
                    }

                    double fg;
                    try {
                        fg = Double.parseDouble(fgStr);
                    } catch (NumberFormatException e) {
                        // Skip non-numeric grades (e.g. "I", "W", "A")
                        continue;
                    }

                    count++;
                    sum += fg;
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to compute stats for sectionId=" + sectionId, e);
        }

        SectionStats stats = new SectionStats();
        if (count == 0) {
            stats.setAverage(Double.NaN);
            stats.setStudentCount(totalEnrolled);
            return stats;
        }

        stats.setAverage(sum / count);
        stats.setStudentCount(totalEnrolled);

        return stats;
    }

}
