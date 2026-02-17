package edu.univ.erp.service;

import edu.univ.erp.auth.AuthRepository;
import edu.univ.erp.auth.AuthService;
import edu.univ.erp.data.CourseRepository;
import edu.univ.erp.data.InstructorRepository;
import edu.univ.erp.data.SectionRepository;
import edu.univ.erp.data.SettingsRepository;
import edu.univ.erp.data.StudentRepository;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.InstructorAssignmentOption;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.UserAccount;
import edu.univ.erp.domain.UserProvisioningResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdminService {

    private final MaintenanceService maintenanceService = new MaintenanceService();
    private final SettingsRepository settingsRepository = new SettingsRepository();
    private final CourseRepository courseRepository = new CourseRepository();
    private final SectionRepository sectionRepository = new SectionRepository();
    private final StudentRepository studentRepository = new StudentRepository();
    private final InstructorRepository instructorRepository = new InstructorRepository();
    private final AuthService authService = new AuthService();
    private final AuthRepository authRepository = new AuthRepository();

    public void setMaintenanceMode(boolean maintenanceOn, String bannerMessage) {
        maintenanceService.setMaintenanceOn(maintenanceOn);
        maintenanceService.setMaintenanceBanner(bannerMessage);
    }

    public boolean isMaintenanceOn() {
        return maintenanceService.isMaintenanceOn();
    }

    public String getMaintenanceBanner() {
        return maintenanceService.getMaintenanceBanner();
    }

    public void createCourse(Course course) {
        if (course == null || isBlank(course.getCode()) || isBlank(course.getTitle())) {
            throw new IllegalArgumentException("Course code and title are required.");
        }
        courseRepository.insert(course);
    }

    public void updateCourse(Course course) {
        if (course == null || isBlank(course.getCode())) {
            throw new IllegalArgumentException("Course code is required for update.");
        }
        courseRepository.update(course);
    }

    public void deleteCourse(String courseCode) {
        if (isBlank(courseCode)) {
            throw new IllegalArgumentException("Course code is required.");
        }
        courseRepository.deleteByCode(courseCode);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public void createSection(Section section) {
        if (section == null) {
            throw new IllegalArgumentException("Section must not be null.");
        }
        sectionRepository.insert(section);
    }

    public void updateSection(Section section) {
        if (section == null || section.getSectionId() == null || section.getSectionId().isBlank()) {
            throw new IllegalArgumentException("Valid section ID is required for update.");
        }
        sectionRepository.update(section);
    }

    public void deleteSection(String sectionId) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("Section ID must not be blank for deletion.");
        }
        sectionRepository.deleteById(sectionId);
    }

    public List<Section> getAllSections() {
        return sectionRepository.findAll();
    }


    public void assignInstructor(String sectionId, long instructorId) {
        if (sectionId == null || sectionId.isBlank() || instructorId <= 0) {
            throw new IllegalArgumentException("Section ID must not be blank and Instructor ID must be positive.");
        }
        sectionRepository.assignInstructor(sectionId, instructorId);
    }

    public List<InstructorAssignmentOption> getInstructorOptions() {
        List<Instructor> instructors = instructorRepository.findAll();
        List<InstructorAssignmentOption> options = new ArrayList<>();
        for (Instructor instructor : instructors) {
            UserAccount account = authRepository.findByUserId(instructor.getUserId());
            String username = (account != null && account.getUsername() != null)
                    ? account.getUsername()
                    : "user-" + instructor.getUserId();
            options.add(new InstructorAssignmentOption(
                    instructor.getInstructorId(),
                    username,
                    instructor.getDepartment()
            ));
        }
        return options;
    }

    public UserProvisioningResult createUser(String username,
                                             String role,
                                             String rawPassword,
                                             String studentRollNo,
                                             String studentProgram,
                                             Integer studentYear,
                                             String instructorDepartment) {
        if (isBlank(role)) {
            throw new IllegalArgumentException("Role is required.");
        }

        String normalizedRole = role.trim().toUpperCase();

        if ("STUDENT".equals(normalizedRole) && isBlank(studentRollNo)) {
            throw new IllegalArgumentException("Student roll number is required when creating student accounts.");
        }
        if ("INSTRUCTOR".equals(normalizedRole) && isBlank(instructorDepartment)) {
            throw new IllegalArgumentException("Department is required when creating instructor accounts.");
        }

        UserAccount account = authService.createUser(username, normalizedRole, rawPassword);
        if (account == null) {
            return null;
        }

        UserProvisioningResult result =
                new UserProvisioningResult(account.getUserId(), account.getUsername(), account.getRole());

        try {
            if (account.isStudent()) {
                Student profile = createStudentProfile(account, studentRollNo, studentProgram, studentYear);
                studentRepository.insert(profile);
                result.setStudentId(profile.getStudentId());
                result.setStudentRollNo(profile.getRollNo());
            } else if (account.isInstructor()) {
                Instructor profile = createInstructorProfile(account, instructorDepartment);
                instructorRepository.insert(profile);
                result.setInstructorId(profile.getInstructorId());
                result.setInstructorDepartment(profile.getDepartment());
            }
        } catch (RuntimeException e) {
            // Bubble up with context so the caller can inform the admin.
            throw new RuntimeException("Auth user created (id=" + account.getUserId()
                    + ") but failed to provision ERP profile: " + e.getMessage(), e);
        }

        return result;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Student createStudentProfile(UserAccount account,
                                         String studentRollNo,
                                         String program,
                                         Integer year) {
        Student student = new Student();
        student.setUserId(account.getUserId());
        String roll = isBlank(studentRollNo) ? "STU-" + account.getUserId() : studentRollNo.trim();
        student.setRollNo(roll);
        student.setProgram(isBlank(program) ? "UNDECLARED" : program.trim());
        int safeYear = (year == null || year < 1) ? 1 : year;
        student.setYear(safeYear);
        return student;
    }

    private Instructor createInstructorProfile(UserAccount account, String department) {
        Instructor instructor = new Instructor();
        instructor.setUserId(account.getUserId());
        instructor.setDepartment(isBlank(department) ? "UNASSIGNED" : department.trim());
        return instructor;
    }
}
