package com.sms.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a Student entity in the management system.
 */
public class Student {

    private String studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String course;
    private int year;
    private Map<String, Double> grades; // subject -> grade (0-100)

    public Student(String studentId, String firstName, String lastName,
                   String email, String phone, LocalDate dateOfBirth,
                   String course, int year) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.course = course;
        this.year = year;
        this.grades = new HashMap<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getStudentId()      { return studentId; }
    public String getFirstName()      { return firstName; }
    public String getLastName()       { return lastName; }
    public String getFullName()       { return firstName + " " + lastName; }
    public String getEmail()          { return email; }
    public String getPhone()          { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getCourse()         { return course; }
    public int    getYear()           { return year; }
    public Map<String, Double> getGrades() { return new HashMap<>(grades); }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setFirstName(String firstName)       { this.firstName = firstName; }
    public void setLastName(String lastName)         { this.lastName = lastName; }
    public void setEmail(String email)               { this.email = email; }
    public void setPhone(String phone)               { this.phone = phone; }
    public void setDateOfBirth(LocalDate dob)        { this.dateOfBirth = dob; }
    public void setCourse(String course)             { this.course = course; }
    public void setYear(int year)                    { this.year = year; }

    // ── Grade helpers ─────────────────────────────────────────────────────────

    public void addGrade(String subject, double grade) {
        grades.put(subject, grade);
    }

    public double calculateGPA() {
        if (grades.isEmpty()) return 0.0;
        double total = grades.values().stream().mapToDouble(Double::doubleValue).sum();
        return total / grades.size();
    }

    public String getLetterGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    // ── toString ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format(
            "Student{id='%s', name='%s', email='%s', course='%s', year=%d}",
            studentId, getFullName(), email, course, year
        );
    }
}
