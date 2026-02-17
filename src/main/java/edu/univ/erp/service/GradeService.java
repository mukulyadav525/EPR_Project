package edu.univ.erp.service;

import edu.univ.erp.auth.SessionContext;
import edu.univ.erp.data.EnrollmentRepository;
import edu.univ.erp.data.GradeRepository;
import edu.univ.erp.data.InstructorRepository;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.SectionStats;
import edu.univ.erp.domain.UserAccount;

import java.util.List;

public class GradeService {

    private final GradeRepository gradeRepository = new GradeRepository();
    private final EnrollmentRepository enrollmentRepository = new EnrollmentRepository();
    private final InstructorRepository instructorRepository = new InstructorRepository();
    private final MaintenanceService maintenanceService = new MaintenanceService();

    private Long getCurrentInstructorIdOrNull() {
        UserAccount current = SessionContext.getCurrentUser();
        if (current == null || !"INSTRUCTOR".equalsIgnoreCase(current.getRole())) {
            return null;
        }
        Instructor instructor = instructorRepository.findByUserId(current.getUserId());
        return (instructor != null) ? instructor.getInstructorId() : null;
    }

    private boolean canModifyEnrollment(long enrollmentId) {
        if (maintenanceService.isMaintenanceOn()) {
            return false;
        }
        Long instructorId = getCurrentInstructorIdOrNull();
        if (instructorId == null) {
            return false;
        }
        return enrollmentRepository.isInstructorOfEnrollment(instructorId, enrollmentId);
    }

    public List<Grade> getGradesByEnrollment(long enrollmentId) {
        if (enrollmentId <= 0) {
            throw new IllegalArgumentException("Enrollment ID must be positive.");
        }
        return gradeRepository.findByEnrollment(enrollmentId);
    }

}
