package com.sms.exception;

public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String studentId) {
        super("A student with ID '" + studentId + "' already exists.");
    }
}
