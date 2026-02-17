package edu.univ.erp.api.admin;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.InstructorAssignmentOption;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.UserProvisioningResult;
import edu.univ.erp.service.AdminService;

import java.util.List;

public class AdminApi {

    private final AdminService adminService = new AdminService();

    public ApiResponse<Void> setMaintenanceMode(boolean maintenanceOn, String bannerMessage) {
        try {
            adminService.setMaintenanceMode(maintenanceOn, bannerMessage);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Failed to update maintenance: " + e.getMessage());
        }
    }


    public ApiResponse<MaintenanceStatus> getMaintenanceStatus() {
        try {
            boolean on = adminService.isMaintenanceOn();
            String banner = adminService.getMaintenanceBanner();
            return ApiResponse.ok(new MaintenanceStatus(on, banner));
        } catch (Exception e) {
            return ApiResponse.fail("Failed to get maintenance status: " + e.getMessage());
        }
    }

    public ApiResponse<UserProvisioningResult> createUser(String username,
                                                          String role,
                                                          String password,
                                                          String studentRollNo,
                                                          String studentProgram,
                                                          Integer studentYear,
                                                          String instructorDepartment) {
        try {
            UserProvisioningResult result = adminService.createUser(
                    username,
                    role,
                    password,
                    studentRollNo,
                    studentProgram,
                    studentYear,
                    instructorDepartment
            );
            if (result == null) {
                return ApiResponse.fail("Failed to create user. Username may already exist.");
            }
            String details = buildProvisioningMessage(result);
            return ApiResponse.ok(details, result);
        } catch (Exception e) {
            return ApiResponse.fail("Error creating user: " + e.getMessage());
        }
    }

    public ApiResponse<Void> createCourse(Course course) {
        if (course == null) {
            return ApiResponse.fail("Course must not be null.");
        }
        try {
            adminService.createCourse(course);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error creating course: " + e.getMessage());
        }
    }

    private String buildProvisioningMessage(UserProvisioningResult result) {
        StringBuilder builder = new StringBuilder("User created. User ID: ")
                .append(result.getUserId());

        if (result.hasStudentProfile()) {
            builder.append(", Student ID: ").append(result.getStudentId())
                    .append(" (Roll ").append(result.getStudentRollNo()).append(')');
        }

        if (result.hasInstructorProfile()) {
            builder.append(", Instructor ID: ").append(result.getInstructorId());
        }

        return builder.toString();
    }

    public ApiResponse<Void> updateCourse(Course course) {
        if (course == null) {
            return ApiResponse.fail("Course must not be null.");
        }
        try {
            adminService.updateCourse(course);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error updating course: " + e.getMessage());
        }
    }

    public ApiResponse<Void> deleteCourse(String courseCode) {
        try {
            adminService.deleteCourse(courseCode);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error deleting course: " + e.getMessage());
        }
    }

    public ApiResponse<List<Course>> getAllCourses() {
        try {
            List<Course> courses = adminService.getAllCourses();
            return ApiResponse.ok(courses);
        } catch (Exception e) {
            return ApiResponse.fail("Error loading courses: " + e.getMessage());
        }
    }

    public ApiResponse<Void> createSection(Section section) {
        if (section == null) {
            return ApiResponse.fail("Section must not be null.");
        }
        try {
            adminService.createSection(section);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error creating section: " + e.getMessage());
        }
    }

    public ApiResponse<Void> updateSection(Section section) {
        if (section == null) {
            return ApiResponse.fail("Section must not be null.");
        }
        try {
            adminService.updateSection(section);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error updating section: " + e.getMessage());
        }
    }

    public ApiResponse<Void> deleteSection(String sectionId) {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            return ApiResponse.fail("Section ID is required.");
        }
        try {
            adminService.deleteSection(sectionId.trim());
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error deleting section: " + e.getMessage());
        }
    }

    public ApiResponse<List<Section>> getAllSections() {
        try {
            List<Section> sections = adminService.getAllSections();
            return ApiResponse.ok(sections);
        } catch (Exception e) {
            return ApiResponse.fail("Error loading sections: " + e.getMessage());
        }
    }

    public ApiResponse<Void> assignInstructor(String sectionId, long instructorId) {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            return ApiResponse.fail("Section ID is required.");
        }
        try {
            adminService.assignInstructor(sectionId.trim(), instructorId);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.fail("Error assigning instructor: " + e.getMessage());
        }
    }

    public ApiResponse<List<InstructorAssignmentOption>> getInstructorOptions() {
        try {
            List<InstructorAssignmentOption> options = adminService.getInstructorOptions();
            return ApiResponse.ok(options);
        } catch (Exception e) {
            return ApiResponse.fail("Error loading instructors: " + e.getMessage());
        }
    }

    public static class MaintenanceStatus {
        public boolean on;
        public String banner;

        public MaintenanceStatus(boolean on, String banner) {
            this.on = on;
            this.banner = banner;
        }
    }
}
