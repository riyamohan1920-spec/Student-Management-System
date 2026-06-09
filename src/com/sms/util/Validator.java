package com.sms.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Utility class for input validation.
 */
public class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[0-9]{7,15}$");
    private static final Pattern STUDENT_ID_PATTERN =
            Pattern.compile("^[A-Z]{2,4}\\d{3,6}$");

    private Validator() {}

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) return true; // phone is optional
        String cleaned = phone.replaceAll("[\\s\\-()]", "");
        return PHONE_PATTERN.matcher(cleaned).matches();
    }

    public static boolean isValidStudentId(String id) {
        return id != null && STUDENT_ID_PATTERN.matcher(id.trim().toUpperCase()).matches();
    }

    public static boolean isValidYear(int year) {
        return year >= 1 && year <= 6;
    }

    public static boolean isValidGrade(double grade) {
        return grade >= 0 && grade <= 100;
    }

    public static boolean isValidDateOfBirth(LocalDate dob) {
        if (dob == null) return false;
        LocalDate minAge = LocalDate.now().minusYears(5);
        LocalDate maxAge = LocalDate.now().minusYears(100);
        return dob.isBefore(minAge) && dob.isAfter(maxAge);
    }

    public static boolean isNonBlank(String value) {
        return value != null && !value.isBlank();
    }
}
