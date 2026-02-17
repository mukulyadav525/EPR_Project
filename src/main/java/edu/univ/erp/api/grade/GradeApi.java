package edu.univ.erp.api.grade;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.SectionStats;
import edu.univ.erp.service.GradeService;

import java.util.List;

public class GradeApi {

    private final GradeService gradeService = new GradeService();

    public ApiResponse<List<Grade>> getGradesByEnrollment(long enrollmentId) {
        if (enrollmentId <= 0) {
            return ApiResponse.fail("Invalid enrollment ID.");
        }
        try {
            List<Grade> grades = gradeService.getGradesByEnrollment(enrollmentId);
            return ApiResponse.ok(grades);
        } catch (Exception e) {
            return ApiResponse.fail("Failed to load grades: " + e.getMessage());
        }
    }
}
