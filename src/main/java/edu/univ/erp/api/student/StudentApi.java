package edu.univ.erp.api.student;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.service.StudentService;

import java.util.List;

public class StudentApi {

    private final StudentService studentService = new StudentService();

    public ApiResponse<Void> registerInSection(String sectionId) {
        try {
            if (sectionId == null || sectionId.isBlank()) {
                return ApiResponse.fail("Section ID is required.");
            }

            String errorMessage = studentService.registerCurrentStudentInSection(sectionId.trim());
            if (errorMessage == null) {
                return ApiResponse.ok("Section registered successfully.", null);
            }

            return ApiResponse.fail(errorMessage);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Unexpected error registering section: " + e.getMessage());
        }
    }

    public ApiResponse<Void> dropSection(String sectionId) {
        try {
            if (sectionId == null || sectionId.isBlank()) {
                return ApiResponse.fail("Section ID is required.");
            }

            String errorMessage = studentService.dropCurrentStudentFromSection(sectionId.trim());
            if (errorMessage == null) {
                return ApiResponse.ok("Section dropped successfully.", null);
            }

            return ApiResponse.fail(errorMessage);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Unexpected error dropping section: " + e.getMessage());
        }
    }

    public ApiResponse<List<Enrollment>> myEnrollments() {
        try {
            List<Enrollment> enrollments = studentService.getMyEnrollments();
            return ApiResponse.ok(enrollments);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Failed to load enrolled sections: " + e.getMessage());
        }
    }

    public ApiResponse<edu.univ.erp.domain.Student> getStudentProfile() {
        try {
            edu.univ.erp.domain.Student student = studentService.getCurrentStudentProfile();
            if (student == null) {
                return ApiResponse.fail("Student profile not found.");
            }
            return ApiResponse.ok(student);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Failed to fetch student profile: " + e.getMessage());
        }
    }
}
