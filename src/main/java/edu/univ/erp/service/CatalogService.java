package edu.univ.erp.service;

import edu.univ.erp.data.CourseRepository;
import edu.univ.erp.data.EnrollmentRepository;
import edu.univ.erp.data.SectionRepository;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CatalogService {

    private final SectionRepository sectionRepository = new SectionRepository();
    private final CourseRepository courseRepository = new CourseRepository();
    private final EnrollmentRepository enrollmentRepository = new EnrollmentRepository();

    public List<Section> listAllSectionsWithDetails() {
        List<Section> sections = sectionRepository.findAll();
        if (sections.isEmpty()) {
            return sections;
        }

        List<Course> courses = courseRepository.findAll();
        Map<String, Course> courseByCode = new HashMap<String, Course>();
        for (Course c : courses) {
            if (c.getCode() != null) {
                courseByCode.put(c.getCode(), c);
            }
        }

        for (Section s : sections) {
            if (s.getCourseCode() != null) {
                Course c = courseByCode.get(s.getCourseCode());
                if (c != null) {
                    s.setCourseTitle(c.getTitle());
                    s.setCredits(c.getCredits());
                    s.setRegistrationDeadline(c.getRegistrationDeadline());
                    s.setDropDeadline(c.getDropDeadline());
                }
            }

            if (s.getSectionId() != null) {
                int taken = enrollmentRepository.countBySection(s.getSectionId());
                s.setSeatsTaken(taken);
                s.setSeatsAvailable(Math.max(0, s.getCapacity() - taken));
            }
        }

        return sections;
    }
}
