package com.sms.service;

import com.sms.exception.DuplicateStudentException;
import com.sms.exception.StudentNotFoundException;
import com.sms.model.Student;
import com.sms.repository.StudentRepository;
import com.sms.util.Validator;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business logic layer for student operations.
 */
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    // ── Add ─────────────────────────────────────────────────────────────────

    public Student addStudent(String id, String firstName, String lastName,
                              String email, String phone, LocalDate dob,
                              String course, int year) {
        String normalizedId = id.toUpperCase().trim();

        if (repository.existsById(normalizedId))
            throw new DuplicateStudentException(normalizedId);

        validateStudentFields(normalizedId, firstName, lastName, email, phone, dob, year);

        Student student = new Student(normalizedId, firstName.trim(), lastName.trim(),
                email.trim(), phone.trim(), dob, course.trim(), year);
        repository.save(student);
        return student;
    }

    // ── Find ─────────────────────────────────────────────────────────────────

    public Student getById(String studentId) {
        return repository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public List<Student> searchByName(String name) {
        return repository.findByName(name);
    }

    public List<Student> getByCourse(String course) {
        return repository.findByCourse(course);
    }

    public boolean exists(String studentId) {
        return repository.existsById(studentId.toUpperCase());
    }

    public int getTotalCount() {
        return repository.count();
    }

    // ── Update ───────────────────────────────────────────────────────────────

    public Student updateStudent(String id, String firstName, String lastName,
                                 String email, String phone, LocalDate dob,
                                 String course, int year) {
        Student student = getById(id.toUpperCase());

        validateStudentFields(id, firstName, lastName, email, phone, dob, year);

        student.setFirstName(firstName.trim());
        student.setLastName(lastName.trim());
        student.setEmail(email.trim());
        student.setPhone(phone.trim());
        student.setDateOfBirth(dob);
        student.setCourse(course.trim());
        student.setYear(year);

        repository.update(student);
        return student;
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    public void deleteStudent(String studentId) {
        String id = studentId.toUpperCase();
        if (!repository.delete(id))
            throw new StudentNotFoundException(id);
    }

    // ── Grades ───────────────────────────────────────────────────────────────

    public void addGrade(String studentId, String subject, double grade) {
        if (!Validator.isValidGrade(grade))
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        Student student = getById(studentId.toUpperCase());
        student.addGrade(subject.trim(), grade);
        repository.update(student);
    }

    // ── Statistics ───────────────────────────────────────────────────────────

    public Map<String, Long> countByCourse() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Student::getCourse, Collectors.counting()));
    }

    public List<Student> getTopPerformers(int n) {
        return repository.findAll().stream()
                .filter(s -> !s.getGrades().isEmpty())
                .sorted(Comparator.comparingDouble(Student::calculateGPA).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public OptionalDouble getAverageGPA() {
        return repository.findAll().stream()
                .filter(s -> !s.getGrades().isEmpty())
                .mapToDouble(Student::calculateGPA)
                .average();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void validateStudentFields(String id, String firstName, String lastName,
                                       String email, String phone, LocalDate dob, int year) {
        if (!Validator.isValidStudentId(id))
            throw new IllegalArgumentException(
                    "Invalid student ID '" + id + "'. Expected format: 2-4 uppercase letters + 3-6 digits (e.g., CS12345).");
        if (!Validator.isNonBlank(firstName))
            throw new IllegalArgumentException("First name cannot be blank.");
        if (!Validator.isNonBlank(lastName))
            throw new IllegalArgumentException("Last name cannot be blank.");
        if (!Validator.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email address: " + email);
        if (!Validator.isValidPhone(phone))
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        if (!Validator.isValidDateOfBirth(dob))
            throw new IllegalArgumentException("Invalid date of birth.");
        if (!Validator.isValidYear(year))
            throw new IllegalArgumentException("Year must be between 1 and 6.");
    }
}
