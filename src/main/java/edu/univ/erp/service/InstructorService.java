package edu.univ.erp.service;

import edu.univ.erp.auth.AuthRepository;
import edu.univ.erp.auth.SessionContext;
import edu.univ.erp.data.EnrollmentRepository;
import edu.univ.erp.data.GradeRepository;
import edu.univ.erp.data.InstructorRepository;
import edu.univ.erp.data.SectionRepository;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.SectionStats;
import edu.univ.erp.domain.UserAccount;

import java.util.List;

public class InstructorService {

    private final InstructorRepository instructorRepository = new InstructorRepository();
    private final SectionRepository sectionRepository = new SectionRepository();
    private final edu.univ.erp.data.CourseRepository courseRepository = new edu.univ.erp.data.CourseRepository();
    private final EnrollmentRepository enrollmentRepository = new EnrollmentRepository();
    private final GradeRepository gradeRepository = new GradeRepository();
    private final MaintenanceService maintenanceService = new MaintenanceService();
    private final AuthRepository authRepository = new AuthRepository();

    private Instructor currentInstructorOrError() {
        UserAccount u = SessionContext.getCurrentUser();
        if (u == null || !"INSTRUCTOR".equalsIgnoreCase(u.getRole())) {
            return null;
        }
        return instructorRepository.findByUserId(u.getUserId());
    }

    public List<Section> getMySections() {
        Instructor instructor = currentInstructorOrError();
        if (instructor == null) {
            return List.of();
        }
        List<Section> sections = sectionRepository.findByInstructor(instructor.getInstructorId());

        for (Section section : sections) {
            edu.univ.erp.domain.Course course = courseRepository.findByCode(section.getCourseCode());
            if (course != null) {
                section.setCourseTitle(course.getTitle());
                section.setCredits(course.getCredits());
            }
        }

        return sections;
    }

    public String enterScore(long enrollmentId, String component, double score) {
        if (maintenanceService.isMaintenanceOn()) {
            return "Grades cannot be edited: maintenance mode is ON.";
        }

        Instructor instructor = currentInstructorOrError();
        if (instructor == null) {
            return "Not authorized: only instructors can enter scores.";
        }

        if (enrollmentId <= 0) {
            return "Invalid enrollment ID.";
        }
        if (component == null || component.isBlank()) {
            return "Component name cannot be empty.";
        }
        if (score < 0) {
            return "Score cannot be negative.";
        }

        if (!isAuthorizedForEnrollment(instructor, enrollmentId)) {
            return "Not authorized: you do not teach the section for this enrollment.";
        }

        gradeRepository.upsertComponent(enrollmentId, component.trim().toUpperCase(), score);
        return null;
    }

    public String setFinalGrade(long enrollmentId, double finalScore) {
        if (maintenanceService.isMaintenanceOn()) {
            return "Grades cannot be edited: maintenance mode is ON.";
        }

        Instructor instructor = currentInstructorOrError();
        if (instructor == null) {
            return "Not authorized: only instructors can set final grades.";
        }

        if (enrollmentId <= 0) {
            return "Invalid enrollment ID.";
        }
        if (finalScore < 0) {
            return "Final score cannot be negative.";
        }

        if (!isAuthorizedForEnrollment(instructor, enrollmentId)) {
            return "Not authorized: you do not teach the section for this enrollment.";
        }

        gradeRepository.setFinalGrade(enrollmentId, finalScore);
        return null;
    }

    public SectionStats getSectionStats(String sectionId) {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            return null;
        }
        sectionId = sectionId.trim();

        Instructor instructor = currentInstructorOrError();
        if (instructor == null) {
            return null;
        }

        if (!isAuthorizedForSection(instructor, sectionId)) {
            return null;
        }

        return gradeRepository.getSectionStats(sectionId);
    }

    public List<Enrollment> getSectionEnrollments(String sectionId) {
        Instructor instructor = currentInstructorOrError();
        if (instructor == null || sectionId == null || sectionId.trim().isEmpty()) {
            return List.of();
        }
        List<Enrollment> enrollments = enrollmentRepository.findBySectionForInstructor(instructor.getInstructorId(),
                sectionId.trim());

        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudent() != null && enrollment.getStudent().getUserId() > 0) {
                UserAccount account = authRepository.findByUserId(enrollment.getStudent().getUserId());
                if (account != null) {
                    enrollment.getStudent().setUsername(account.getUsername());
                }
            }
        }

        return enrollments;
    }

    private boolean isAuthorizedForEnrollment(Instructor instructor, long enrollmentId) {
        if (instructor == null || enrollmentId <= 0) {
            return false;
        }
        return enrollmentRepository.isInstructorOfEnrollment(instructor.getInstructorId(), enrollmentId);
    }

    private boolean isAuthorizedForSection(Instructor instructor, String sectionId) {
        if (instructor == null || sectionId == null || sectionId.trim().isEmpty()) {
            return false;
        }
        return sectionRepository.isInstructorOfSection(instructor.getInstructorId(), sectionId.trim());
    }
}
