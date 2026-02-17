package edu.univ.erp.service;

import edu.univ.erp.auth.SessionContext;
import edu.univ.erp.data.EnrollmentRepository;
import edu.univ.erp.data.SectionRepository;
import edu.univ.erp.data.SettingsRepository;
import edu.univ.erp.data.StudentRepository;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.UserAccount;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class StudentService {

    private final StudentRepository studentRepository = new StudentRepository();
    private final SectionRepository sectionRepository = new SectionRepository();
    private final EnrollmentRepository enrollmentRepository = new EnrollmentRepository();
    private final SettingsRepository settingsRepository = new SettingsRepository();
    private final MaintenanceService maintenanceService = new MaintenanceService();

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Student currentStudentOrError() {
        UserAccount currentUser = SessionContext.getCurrentUser();
        if (currentUser == null || !"STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            return null;
        }
        return studentRepository.findByUserId(currentUser.getUserId());
    }

    public Student getCurrentStudentProfile() {
        return currentStudentOrError();
    }

    public String registerCurrentStudentInSection(String sectionId) {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            return "Section ID is required.";
        }
        sectionId = sectionId.trim();

        Student student = currentStudentOrError();
        if (student == null) {
            return "Only logged-in students can register.";
        }

        if (maintenanceService.isMaintenanceOn()) {
            return "Registration is disabled: maintenance mode is ON.";
        }

        Section section = sectionRepository.findById(sectionId);
        if (section == null) {
            return "Section not found.";
        }

        edu.univ.erp.data.CourseRepository courseRepo = new edu.univ.erp.data.CourseRepository();
        edu.univ.erp.domain.Course course = courseRepo.findByCode(section.getCourseCode());

        java.time.LocalDate courseRegDeadline = (course != null) ? course.getRegistrationDeadline() : null;
        if (courseRegDeadline != null) {
            if (java.time.LocalDate.now().isAfter(courseRegDeadline)) {
                return "Registration deadline for this course (" + courseRegDeadline + ") has passed.";
            }
        } else {
            LocalDateTime registrationDeadline = settingsRepository.getRegistrationDeadline();
            if (registrationDeadline != null && LocalDateTime.now().isAfter(registrationDeadline)) {
                return "Registration deadline (" + registrationDeadline.format(DISPLAY_FORMAT)
                        + ") has passed. You can no longer register.";
            }
        }

        if (enrollmentRepository.exists(student.getStudentId(), sectionId)) {
            return "You are already registered in this section.";
        }

        int enrolledCount = enrollmentRepository.countBySection(sectionId);
        if (enrolledCount >= section.getCapacity()) {
            return "Section full.";
        }

        boolean success = enrollmentRepository.insert(student.getStudentId(), sectionId);
        return success ? null : "Failed to register. Please try again.";
    }

    public String dropCurrentStudentFromSection(String sectionId) {
        if (sectionId == null || sectionId.trim().isEmpty()) {
            return "Section ID is required.";
        }
        sectionId = sectionId.trim();

        Student student = currentStudentOrError();
        if (student == null) {
            return "Only logged-in students can drop.";
        }

        if (maintenanceService.isMaintenanceOn()) {
            return "Drop is disabled: maintenance mode is ON.";
        }

        Section section = sectionRepository.findById(sectionId);
        if (section == null) {
            return "Section not found.";
        }

        edu.univ.erp.data.CourseRepository courseRepo = new edu.univ.erp.data.CourseRepository();
        edu.univ.erp.domain.Course course = courseRepo.findByCode(section.getCourseCode());

        java.time.LocalDate courseDropDeadline = (course != null) ? course.getDropDeadline() : null;
        if (courseDropDeadline != null) {
            if (java.time.LocalDate.now().isAfter(courseDropDeadline)) {
                return "Drop deadline for this course (" + courseDropDeadline + ") has passed.";
            }
        } else {
            LocalDateTime dropDeadline = settingsRepository.getDropDeadline();
            if (dropDeadline != null && LocalDateTime.now().isAfter(dropDeadline)) {
                return "The drop deadline (" + dropDeadline.format(DISPLAY_FORMAT)
                        + ") has passed. You can no longer drop sections.";
            }
        }

        boolean success = enrollmentRepository.delete(student.getStudentId(), sectionId);
        return success ? null : "Not enrolled in this section or drop failed.";
    }

    public List<Enrollment> getMyEnrollments() {
        Student student = currentStudentOrError();
        if (student == null) {
            return Collections.emptyList();
        }
        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student.getStudentId());

        edu.univ.erp.data.CourseRepository courseRepo = new edu.univ.erp.data.CourseRepository();
        java.util.Map<String, edu.univ.erp.domain.Course> courseCache = new java.util.HashMap<>();

        for (Enrollment e : enrollments) {
            Section s = e.getSection();
            if (s != null && s.getCourseCode() != null) {
                String code = s.getCourseCode();
                edu.univ.erp.domain.Course c = courseCache.computeIfAbsent(code, courseRepo::findByCode);
                if (c != null) {
                    s.setRegistrationDeadline(c.getRegistrationDeadline());
                    s.setDropDeadline(c.getDropDeadline());
                }
            }
        }
        return enrollments;
    }

}
