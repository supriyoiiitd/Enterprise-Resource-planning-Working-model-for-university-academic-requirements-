package edu.univ.erp.domain;

public class Section {
    private int sectionId;
    private String courseCode;
    private String sectionName; // NEW field for "A", "B", etc.
    private int instructorId;
    private String instructorName;
    private String dayOfWeek;
    private String startTime;
    private String room;
    private int capacity;
    private int enrolled; // To track how full it is

    public Section() {}

    public Section(String courseCode, String sectionName, int instructorId, String day, String time, String room, int cap) {
        this.courseCode = courseCode;
        this.sectionName = sectionName;
        this.instructorId = instructorId;
        this.dayOfWeek = day;
        this.startTime = time;
        this.room = room;
        this.capacity = cap;
    }

    // Getters and Setters
    public int getSectionId() { return sectionId; }
    public void setSectionId(int id) { this.sectionId = id; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String c) { this.courseCode = c; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public int getInstructorId() { return instructorId; }
    public void setInstructorId(int id) { this.instructorId = id; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String n) { this.instructorName = n; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String d) { this.dayOfWeek = d; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String t) { this.startTime = t; }

    public String getRoom() { return room; }
    public void setRoom(String r) { this.room = r; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int c) { this.capacity = c; }

    public int getEnrolled() { return enrolled; }
    public void setEnrolled(int enrolled) { this.enrolled = enrolled; }

    @Override
    public String toString() {
        return courseCode + " - Sec " + sectionName;
    }
}