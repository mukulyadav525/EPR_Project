package edu.univ.erp.data;

import edu.univ.erp.domain.Section;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionRepository {

    private static final String BASE_SELECT = "SELECT s.section_id, s.course_code, s.instructor_id, " +
            "s.day_time, s.room, s.capacity, s.semester, s.year " +
            "FROM sections s";

    public List<Section> findAll() {
        List<Section> sections = new ArrayList<>();

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(BASE_SELECT);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sections.add(mapRow(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all sections", e);
        }

        return sections;
    }

    public List<Section> findByInstructor(long instructorId) {
        if (instructorId <= 0) {
            throw new IllegalArgumentException("Instructor ID must be positive.");
        }

        List<Section> sections = new ArrayList<>();
        final String sql = BASE_SELECT + " WHERE s.instructor_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, instructorId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sections.add(mapRow(rs));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch sections for instructorId=" + instructorId, e);
        }

        return sections;
    }

    public List<Section> findByCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code must not be empty.");
        }

        List<Section> sections = new ArrayList<>();
        final String sql = BASE_SELECT + " WHERE s.course_code = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseCode.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sections.add(mapRow(rs));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch sections for courseCode=" + courseCode, e);
        }

        return sections;
    }

    public Section findById(String sectionId) {
        if (sectionId == null) {
            throw new IllegalArgumentException("Section ID can't be null.");
        }

        final String sql = BASE_SELECT + " WHERE s.section_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sectionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch section with id=" + sectionId, e);
        }

        return null;
    }

    public void insert(Section section) {
        if (section == null) {
            throw new IllegalArgumentException("Section must not be null.");
        }
        if (section.getSectionId() == null || section.getSectionId().isBlank()) {
            throw new IllegalArgumentException("Section ID is required.");
        }
        if (section.getCourseCode() == null || section.getCourseCode().isBlank()) {
            throw new IllegalArgumentException("Course code is required.");
        }

        final String sql = "INSERT INTO sections " +
                "(section_id, course_code, day_time, room, capacity, semester, year, instructor_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, section.getSectionId());
            ps.setString(2, section.getCourseCode());
            ps.setString(3, section.getDayTime());
            ps.setString(4, section.getRoom());
            ps.setInt(5, section.getCapacity());
            ps.setString(6, section.getSemester());
            ps.setInt(7, section.getYear());
            if (section.getInstructorId() != null) {
                ps.setLong(8, section.getInstructorId());
            } else {
                ps.setNull(8, Types.BIGINT);
            }

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to insert section with id=" + section.getSectionId() +
                            " for courseCode=" + section.getCourseCode(),
                    e);
        }
    }

    public void update(Section section) {
        if (section == null || section.getSectionId() == null || section.getSectionId().isBlank()) {
            throw new IllegalArgumentException("Section ID is required for update.");
        }

        final String sql = "UPDATE sections " +
                "SET course_code=?, day_time=?, room=?, capacity=?, semester=?, year=?, instructor_id=? " +
                "WHERE section_id=?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, section.getCourseCode());
            ps.setString(2, section.getDayTime());
            ps.setString(3, section.getRoom());
            ps.setInt(4, section.getCapacity());
            ps.setString(5, section.getSemester());
            ps.setInt(6, section.getYear());

            if (section.getInstructorId() != null) {
                ps.setLong(7, section.getInstructorId());
            } else {
                ps.setNull(7, Types.BIGINT);
            }

            ps.setString(8, section.getSectionId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RuntimeException("Section not found for update: " + section.getSectionId());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update section: " + section.getSectionId(), e);
        }
    }

    public void assignInstructor(String sectionId, long instructorId) {
        if (sectionId == null || sectionId.isBlank() || instructorId <= 0) {
            throw new IllegalArgumentException("Section ID must not be empty and Instructor ID must be positive.");
        }

        final String sql = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, instructorId);
            ps.setString(2, sectionId);
            int rowsUpdated = ps.executeUpdate();

            if (rowsUpdated == 0) {
                throw new RuntimeException("Section not found: " + sectionId);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to assign instructorId=" + instructorId + " to sectionId=" + sectionId + ": "
                            + e.getMessage(),
                    e);
        }
    }

    public void deleteById(String sectionId) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("Section ID must not be empty for deletion.");
        }

        final String sql = "DELETE FROM sections WHERE section_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sectionId);
            int affected = ps.executeUpdate();

            if (affected == 0) {
                throw new RuntimeException("Section not found for deletion: " + sectionId);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to delete section " + sectionId +
                            ". (Check for enrolled students.)",
                    e);
        }
    }

    public boolean isInstructorOfSection(long instructorId, String sectionId) {
        final String sql = "SELECT 1 FROM sections WHERE section_id = ? AND instructor_id = ?";

        try (Connection conn = DbConnectionPool.erpDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sectionId);
            ps.setLong(2, instructorId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            return false;
        }
    }

    private Section mapRow(ResultSet rs) throws SQLException {
        Section s = new Section();
        s.setSectionId(rs.getString("section_id"));
        s.setCourseCode(rs.getString("course_code"));
        s.setInstructorId((Long) rs.getObject("instructor_id"));
        s.setDayTime(rs.getString("day_time"));
        s.setRoom(rs.getString("room"));
        s.setCapacity(rs.getInt("capacity"));
        s.setSemester(rs.getString("semester"));
        s.setYear(rs.getInt("year"));
        s.setInstructorName(null);
        s.setCourseTitle(null);
        s.setCredits(0);
        s.setSeatsTaken(0);
        s.setSeatsAvailable(Math.max(0, s.getCapacity()));

        return s;
    }
}