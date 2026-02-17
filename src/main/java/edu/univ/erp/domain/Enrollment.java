package edu.univ.erp.domain;

public class Enrollment {

    private long enrollmentId;
    private long studentId;
    private String sectionId;
    private String status;
    private Section section;
    private Student student;

    public Enrollment() {
    }

    public Enrollment(long enrollmentId, long studentId, String sectionId, String status) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.status = status;
    }

    public long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public String getSectionId() {
        return sectionId;
    }

    public void setSectionId(String sectionId) {
        this.sectionId = sectionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Section getSection() {
        return section;
    }

    public void setSection(Section section) {
        this.section = section;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", studentId=" + studentId +
                ", sectionId='" + sectionId + '\'' +
                ", status='" + status + '\'' +
                ", section=" + (section != null ? section.getCourseCode() : "null") +
                ", student=" + (student != null ? student.getRollNo() : "null") +
                '}';
    }
}
