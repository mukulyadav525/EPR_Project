package edu.univ.erp.domain;

import java.util.Objects;

public class Section {

    private String sectionId;
    private String courseCode;

    private String courseTitle;
    private int credits;
    private java.time.LocalDate registrationDeadline;
    private java.time.LocalDate dropDeadline;

    private Long instructorId;
    private String instructorName;
    private String dayTime;
    private String room;
    private int capacity;
    private String semester;
    private int year;
    private int seatsTaken;
    private int seatsAvailable;

    public Section() {
    }

    public Section(String sectionId, String courseCode, Long instructorId, String instructorName,
            String dayTime, String room, int capacity, String semester, int year) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.instructorId = instructorId;
        this.instructorName = instructorName;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.semester = semester;
        this.year = year;
    }

    public String getSectionId() {
        return sectionId;
    }

    public void setSectionId(String sectionId) {
        this.sectionId = sectionId;
    }

    public void setId(String sectionId) {
        setSectionId(sectionId);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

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

    public Long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getDayTime() {
        return dayTime;
    }

    public void setDayTime(String dayTime) {
        this.dayTime = dayTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative.");
        }
        this.capacity = capacity;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year < 0) {
            throw new IllegalArgumentException("Year cannot be negative.");
        }
        this.year = year;
    }

    public String getDisplayName() {
        return courseCode + " (" + semester + " " + year + ")";
    }

    public int getSeatsTaken() {
        return seatsTaken;
    }

    public void setSeatsTaken(int seatsTaken) {
        this.seatsTaken = Math.max(0, seatsTaken);
    }

    public int getSeatsAvailable() {
        return seatsAvailable;
    }

    public void setSeatsAvailable(int seatsAvailable) {
        this.seatsAvailable = Math.max(0, seatsAvailable);
    }

    @Override
    public String toString() {
        return "Section{" +
                "sectionId='" + sectionId + '\'' +
                ", courseCode='" + courseCode + '\'' +
                ", courseTitle='" + courseTitle + '\'' +
                ", credits=" + credits +
                ", instructorId=" + instructorId +
                ", instructorName='" + instructorName + '\'' +
                ", dayTime='" + dayTime + '\'' +
                ", room='" + room + '\'' +
                ", capacity=" + capacity +
                ", semester='" + semester + '\'' +
                ", year=" + year +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Section))
            return false;
        Section s = (Section) o;
        return Objects.equals(sectionId, s.sectionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sectionId);
    }
}