package edu.univ.erp.domain;

public class InstructorAssignmentOption {

    private long instructorId;
    private String username;
    private String department;

    public InstructorAssignmentOption(long instructorId, String username, String department) {
        this.instructorId = instructorId;
        this.username = username;
        this.department = department;
    }

    public long getInstructorId() {
        return instructorId;
    }

    public String getUsername() {
        return username;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        String name = (username == null || username.isBlank()) ? ("user-" + instructorId) : username.trim();
        String dept = (department == null || department.isBlank()) ? "No Dept" : department.trim();
        return name + " (" + dept + ") - ID #" + instructorId;
    }
}

