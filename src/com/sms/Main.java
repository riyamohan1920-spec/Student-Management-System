package com.sms;

import com.sms.repository.FileStudentRepository;
import com.sms.repository.StudentRepository;
import com.sms.service.StudentService;
import com.sms.ui.ConsoleUI;

/**
 * Entry point for the Student Management System.
 */
public class Main {

    public static void main(String[] args) {
        StudentRepository repository = new FileStudentRepository();
        StudentService    service    = new StudentService(repository);
        ConsoleUI         ui         = new ConsoleUI(service);
        ui.start();
    }
}
