package edu.univ.erp.domain;

public class Course {

    private String code;
    private String title;
    private int credits;

    public Course() {
    }

    public Course(String code, String title, int credits) {
        this.code = code;
        this.title = title;
        this.credits = credits;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        if (credits < 0) {
            throw new IllegalArgumentException("Credits cannot be negative.");
        }
        this.credits = credits;
    }

    private java.time.LocalDate registrationDeadline;
    private java.time.LocalDate dropDeadline;

    public java.time.LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(java.time.LocalDate registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public java.time.LocalDate getDropDeadline() {
        return dropDeadline;
    }

    public void setDropDeadline(java.time.LocalDate dropDeadline) {
        this.dropDeadline = dropDeadline;
    }

    @Override
    public String toString() {
        return "Course{" +
                "code='" + code + '\'' +
                ", title='" + title + '\'' +
                ", credits=" + credits +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Course))
            return false;
        Course c = (Course) o;
        return code != null && code.equalsIgnoreCase(c.code);
    }

    @Override
    public int hashCode() {
        return code != null ? code.toLowerCase().hashCode() : 0;
    }
}
