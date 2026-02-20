package edu.univ.erp.domain;

public class Course {
    private String code;
    private String title;
    private int credits;

    public Course(String c, String t, int cr) {
        this.code = c;
        this.title = t;
        this.credits = cr;
    }
    
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    
    @Override public String toString() { return code + ": " + title; }
}