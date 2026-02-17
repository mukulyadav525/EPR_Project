package edu.univ.erp.data;

import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Student;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentRepository {

    public boolean exists(long studentId, String sectionId) {
        if (studentId <= 0 || sectionId == null || sectionId.isBlank()) {
            return false;
        }
        sectionId = sectionId.trim();

        final String sql =
                "SELECT 1 FROM enrollments " +
                        "WHERE student_id = ? AND section_id = ?";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, studentId);
            statement.setString(2, sectionId);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to check enrollment existence", e);
        }
    }

    public int countBySection(String sectionId) {
        if (sectionId == null || sectionId.isBlank()) {
            return 0;
        }
        sectionId = sectionId.trim();

        final String sql =
                "SELECT COUNT(*) " +
                        "FROM enrollments " +
                        "WHERE section_id = ? AND status = 'ENROLLED'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sectionId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to count enrollments for section: " + sectionId, e);
        }

        return 0;
    }

    public boolean insert(long studentId, String sectionId) {
        if (studentId <= 0 || sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("Student ID must be positive and Section ID must not be blank.");
        }
        sectionId = sectionId.trim();

        final String sql =
                "INSERT INTO enrollments (student_id, section_id, status) " +
                        "VALUES (?, ?, 'ENROLLED')";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, studentId);
            statement.setString(2, sectionId);

            return statement.executeUpdate() == 1;

        } catch (Exception e) {
            throw new RuntimeException("Failed to insert enrollment", e);
        }
    }

    public boolean delete(long studentId, String sectionId) {
        if (studentId <= 0 || sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("Student ID must be positive and Section ID must not be blank.");
        }
        sectionId = sectionId.trim();

        final String sql =
                "DELETE FROM enrollments " +
                        "WHERE student_id = ? AND section_id = ?";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, studentId);
            statement.setString(2, sectionId);

            return statement.executeUpdate() == 1;

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete enrollment", e);
        }
    }

    public List<Enrollment> findByStudent(long studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        if (studentId <= 0) {
            return enrollments;
        }

        final String sql =
                "SELECT " +
                        "  e.enrollment_id, e.student_id, e.section_id, e.status, " +
                        "  s.course_code, s.day_time, s.room, s.capacity, s.semester, s.year " +
                        "FROM enrollments e " +
                        "JOIN sections s ON e.section_id = s.section_id " +
                        "WHERE e.student_id = ? AND e.status = 'ENROLLED'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, studentId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Enrollment enrollment = new Enrollment();
                    enrollment.setEnrollmentId(rs.getLong("enrollment_id"));
                    enrollment.setStudentId(rs.getLong("student_id"));
                    enrollment.setSectionId(rs.getString("section_id"));
                    enrollment.setStatus(rs.getString("status"));

                    Section section = new Section();
                    section.setSectionId(rs.getString("section_id"));
                    section.setCourseCode(rs.getString("course_code"));
                    section.setDayTime(rs.getString("day_time"));
                    section.setRoom(rs.getString("room"));
                    section.setCapacity(rs.getInt("capacity"));
                    section.setSemester(rs.getString("semester"));
                    section.setYear(rs.getInt("year"));

                    enrollment.setSection(section);
                    enrollments.add(enrollment);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch enrollments for student: " + studentId, e);
        }

        return enrollments;
    }

    public List<Enrollment> findBySectionForInstructor(long instructorId, String sectionId) {
        List<Enrollment> enrollments = new ArrayList<>();
        if (instructorId <= 0 || sectionId == null || sectionId.isBlank()) {
            return enrollments;
        }
        sectionId = sectionId.trim();

        final String sql =
                "SELECT " +
                        "  e.enrollment_id, e.student_id, e.section_id, e.status, " +
                        "  st.user_id AS stu_user_id, st.roll_no, st.program, st.year " +
                        "FROM enrollments e " +
                        "JOIN sections s ON e.section_id = s.section_id " +
                        "JOIN students st ON e.student_id = st.student_id " +
                        "WHERE e.section_id = ? AND s.instructor_id = ? AND e.status = 'ENROLLED' " +
                        "ORDER BY st.roll_no";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sectionId);
            statement.setLong(2, instructorId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Enrollment enrollment = new Enrollment();
                    enrollment.setEnrollmentId(rs.getLong("enrollment_id"));
                    enrollment.setStudentId(rs.getLong("student_id"));
                    enrollment.setSectionId(rs.getString("section_id"));
                    enrollment.setStatus(rs.getString("status"));

                    Student student = new Student();
                    student.setStudentId(rs.getLong("student_id"));
                    student.setUserId(rs.getLong("stu_user_id"));
                    student.setRollNo(rs.getString("roll_no"));
                    student.setProgram(rs.getString("program"));
                    student.setYear(rs.getInt("year"));
                    enrollment.setStudent(student);

                    enrollments.add(enrollment);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch enrollments for section " + sectionId, e);
        }

        return enrollments;
    }

    public boolean isInstructorOfEnrollment(long instructorId, long enrollmentId) {
        if (instructorId <= 0 || enrollmentId <= 0) {
            return false;
        }

        final String sql =
                "SELECT 1 " +
                        "FROM enrollments e " +
                        "JOIN sections s ON e.section_id = s.section_id " +
                        "WHERE e.enrollment_id = ? AND s.instructor_id = ?";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, enrollmentId);
            statement.setLong(2, instructorId);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            return false;
        }
    }
}
