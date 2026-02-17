package edu.univ.erp.domain;

public class UserProvisioningResult {

    private final long userId;
    private final String username;
    private final String role;

    private Long studentId;
    private String studentRollNo;

    private Long instructorId;
    private String instructorDepartment;

    public UserProvisioningResult(long userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentRollNo() {
        return studentRollNo;
    }

    public void setStudentRollNo(String studentRollNo) {
        this.studentRollNo = studentRollNo;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }

    public String getInstructorDepartment() {
        return instructorDepartment;
    }

    public void setInstructorDepartment(String instructorDepartment) {
        this.instructorDepartment = instructorDepartment;
    }

    public boolean hasStudentProfile() {
        return studentId != null;
    }

    public boolean hasInstructorProfile() {
        return instructorId != null;
    }
}

