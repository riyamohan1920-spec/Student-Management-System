package com.sms.ui;

import com.sms.model.Student;
import com.sms.service.StudentService;
import com.sms.util.TableFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

/**
 * Console-based UI for the Student Management System.
 */
public class ConsoleUI {

    private static final int WIDTH = 65;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final StudentService service;
    private final Scanner scanner;

    public ConsoleUI(StudentService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ── Entry point ──────────────────────────────────────────────────────────

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = prompt("Enter your choice").trim();
            switch (choice) {
                case "1"  -> addStudent();
                case "2"  -> viewAllStudents();
                case "3"  -> searchStudent();
                case "4"  -> updateStudent();
                case "5"  -> deleteStudent();
                case "6"  -> manageGrades();
                case "7"  -> viewStatistics();
                case "8"  -> viewStudentDetails();
                case "0"  -> { running = false; goodbye(); }
                default   -> System.out.println("  ⚠  Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    // ── Banner & Menus ───────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        TableFormatter.printDivider(WIDTH);
        System.out.println(TableFormatter.center("STUDENT MANAGEMENT SYSTEM", WIDTH));
        System.out.println(TableFormatter.center("v1.0  ·  Java Edition", WIDTH));
        TableFormatter.printDivider(WIDTH);
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println();
        TableFormatter.printHeader("MAIN MENU", WIDTH);
        System.out.println("  1. Add New Student");
        System.out.println("  2. View All Students");
        System.out.println("  3. Search Student");
        System.out.println("  4. Update Student");
        System.out.println("  5. Delete Student");
        System.out.println("  6. Manage Grades");
        System.out.println("  7. Statistics & Reports");
        System.out.println("  8. View Student Details");
        System.out.println("  0. Exit");
        TableFormatter.printDivider(WIDTH);
    }

    // ── 1 · Add Student ──────────────────────────────────────────────────────

    private void addStudent() {
        TableFormatter.printHeader("ADD NEW STUDENT", WIDTH);
        try {
            String id        = prompt("Student ID (e.g. CS12345)").toUpperCase();
            String firstName = prompt("First Name");
            String lastName  = prompt("Last Name");
            String email     = prompt("Email");
            String phone     = prompt("Phone (leave blank to skip)");
            LocalDate dob    = promptDate("Date of Birth (yyyy-MM-dd)");
            String course    = prompt("Course / Programme");
            int year         = promptInt("Year of Study (1-6)");

            Student s = service.addStudent(id, firstName, lastName, email, phone, dob, course, year);
            System.out.println("\n  ✔  Student added successfully: " + s.getFullName()
                    + " (" + s.getStudentId() + ")");
        } catch (Exception e) {
            System.out.println("\n  ✘  " + e.getMessage());
        }
    }

    // ── 2 · View All ─────────────────────────────────────────────────────────

    private void viewAllStudents() {
        List<Student> students = service.getAllStudents();
        TableFormatter.printHeader("ALL STUDENTS  (" + students.size() + " total)", WIDTH);
        if (students.isEmpty()) {
            System.out.println("  No students found.");
            return;
        }
        printStudentTable(students);
    }

    // ── 3 · Search ───────────────────────────────────────────────────────────

    private void searchStudent() {
        TableFormatter.printHeader("SEARCH STUDENT", WIDTH);
        System.out.println("  1. Search by ID");
        System.out.println("  2. Search by Name");
        System.out.println("  3. Search by Course");
        String choice = prompt("Choose search type");

        switch (choice.trim()) {
            case "1" -> {
                String id = prompt("Enter Student ID");
                try {
                    Student s = service.getById(id.toUpperCase());
                    printStudentTable(List.of(s));
                } catch (Exception e) {
                    System.out.println("  ✘  " + e.getMessage());
                }
            }
            case "2" -> {
                String name = prompt("Enter name (partial ok)");
                List<Student> results = service.searchByName(name);
                if (results.isEmpty()) System.out.println("  No matches found.");
                else printStudentTable(results);
            }
            case "3" -> {
                String course = prompt("Enter course name");
                List<Student> results = service.getByCourse(course);
                if (results.isEmpty()) System.out.println("  No students in that course.");
                else printStudentTable(results);
            }
            default -> System.out.println("  ⚠  Invalid option.");
        }
    }

    // ── 4 · Update ───────────────────────────────────────────────────────────

    private void updateStudent() {
        TableFormatter.printHeader("UPDATE STUDENT", WIDTH);
        try {
            String id = prompt("Enter Student ID to update").toUpperCase();
            Student existing = service.getById(id);
            System.out.println("\n  Current details: " + existing.getFullName());
            System.out.println("  (Press Enter to keep existing value)\n");

            String firstName = promptOrDefault("First Name", existing.getFirstName());
            String lastName  = promptOrDefault("Last Name",  existing.getLastName());
            String email     = promptOrDefault("Email",      existing.getEmail());
            String phone     = promptOrDefault("Phone",      existing.getPhone());
            String dobStr    = promptOrDefault("Date of Birth (yyyy-MM-dd)",
                                               existing.getDateOfBirth().toString());
            LocalDate dob;
            try {
                dob = LocalDate.parse(dobStr, DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("  ✘  Invalid date format, update cancelled.");
                return;
            }
            String course  = promptOrDefault("Course", existing.getCourse());
            String yearStr = promptOrDefault("Year",   String.valueOf(existing.getYear()));
            int year;
            try { year = Integer.parseInt(yearStr); }
            catch (NumberFormatException e) { System.out.println("  ✘  Invalid year."); return; }

            service.updateStudent(id, firstName, lastName, email, phone, dob, course, year);
            System.out.println("\n  ✔  Student updated successfully.");
        } catch (Exception e) {
            System.out.println("\n  ✘  " + e.getMessage());
        }
    }

    // ── 5 · Delete ───────────────────────────────────────────────────────────

    private void deleteStudent() {
        TableFormatter.printHeader("DELETE STUDENT", WIDTH);
        try {
            String id = prompt("Enter Student ID to delete").toUpperCase();
            Student s = service.getById(id);
            System.out.println("  About to delete: " + s.getFullName() + " (" + id + ")");
            String confirm = prompt("Are you sure? (yes/no)");
            if (confirm.equalsIgnoreCase("yes")) {
                service.deleteStudent(id);
                System.out.println("  ✔  Student deleted.");
            } else {
                System.out.println("  Cancelled.");
            }
        } catch (Exception e) {
            System.out.println("  ✘  " + e.getMessage());
        }
    }

    // ── 6 · Grades ───────────────────────────────────────────────────────────

    private void manageGrades() {
        TableFormatter.printHeader("MANAGE GRADES", WIDTH);
        try {
            String id      = prompt("Enter Student ID").toUpperCase();
            Student s      = service.getById(id);
            System.out.println("  Student: " + s.getFullName());

            // show existing grades
            Map<String, Double> grades = s.getGrades();
            if (!grades.isEmpty()) {
                System.out.println("\n  Current Grades:");
                grades.forEach((sub, g) ->
                        System.out.printf("    %-20s %.1f  (%s)%n", sub, g, s.getLetterGrade(g)));
                System.out.printf("    %-20s %.2f%n", "GPA:", s.calculateGPA());
            }

            System.out.println();
            String subject = prompt("Subject name (or 'done' to cancel)");
            if (subject.equalsIgnoreCase("done")) return;

            double grade = promptDouble("Grade (0-100)");
            service.addGrade(id, subject, grade);
            System.out.println("  ✔  Grade saved.");
        } catch (Exception e) {
            System.out.println("  ✘  " + e.getMessage());
        }
    }

    // ── 7 · Statistics ───────────────────────────────────────────────────────

    private void viewStatistics() {
        TableFormatter.printHeader("STATISTICS & REPORTS", WIDTH);
        System.out.printf("  Total Students   : %d%n", service.getTotalCount());

        OptionalDouble avg = service.getAverageGPA();
        System.out.printf("  Average GPA      : %s%n",
                avg.isPresent() ? String.format("%.2f", avg.getAsDouble()) : "N/A");

        System.out.println("\n  Students per Course:");
        service.countByCourse().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> System.out.printf("    %-30s %d%n", e.getKey(), e.getValue()));

        List<Student> top = service.getTopPerformers(5);
        if (!top.isEmpty()) {
            System.out.println("\n  Top 5 Performers:");
            int rank = 1;
            for (Student s : top) {
                System.out.printf("    %d. %-25s GPA: %.2f%n",
                        rank++, s.getFullName(), s.calculateGPA());
            }
        }
    }

    // ── 8 · Student Details ──────────────────────────────────────────────────

    private void viewStudentDetails() {
        TableFormatter.printHeader("STUDENT DETAILS", WIDTH);
        try {
            String id  = prompt("Enter Student ID").toUpperCase();
            Student s  = service.getById(id);

            System.out.println();
            TableFormatter.printDivider(WIDTH);
            System.out.printf("  %-18s %s%n",  "Student ID:",     s.getStudentId());
            System.out.printf("  %-18s %s%n",  "Full Name:",      s.getFullName());
            System.out.printf("  %-18s %s%n",  "Email:",          s.getEmail());
            System.out.printf("  %-18s %s%n",  "Phone:",          s.getPhone());
            System.out.printf("  %-18s %s%n",  "Date of Birth:",  s.getDateOfBirth());
            System.out.printf("  %-18s %s%n",  "Course:",         s.getCourse());
            System.out.printf("  %-18s Year %d%n", "Year:",       s.getYear());
            System.out.printf("  %-18s %.2f%n","GPA:",            s.calculateGPA());

            Map<String, Double> grades = s.getGrades();
            if (!grades.isEmpty()) {
                System.out.println("\n  Grades:");
                grades.forEach((sub, g) ->
                        System.out.printf("    %-22s %.1f  [%s]%n", sub, g, s.getLetterGrade(g)));
            } else {
                System.out.println("\n  No grades recorded yet.");
            }
            TableFormatter.printDivider(WIDTH);
        } catch (Exception e) {
            System.out.println("  ✘  " + e.getMessage());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void printStudentTable(List<Student> students) {
        System.out.println();
        System.out.printf("  %-10s %-22s %-25s %-10s %s%n",
                "ID", "Name", "Email", "Course", "Yr");
        TableFormatter.printDivider(WIDTH);
        for (Student s : students) {
            System.out.printf("  %-10s %-22s %-25s %-10s %d%n",
                    s.getStudentId(),
                    truncate(s.getFullName(), 21),
                    truncate(s.getEmail(), 24),
                    truncate(s.getCourse(), 9),
                    s.getYear());
        }
        TableFormatter.printDivider(WIDTH);
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private String prompt(String message) {
        System.out.print("  " + message + ": ");
        return scanner.nextLine();
    }

    private String promptOrDefault(String message, String defaultValue) {
        System.out.print("  " + message + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private int promptInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(prompt(message).trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Please enter a valid number.");
            }
        }
    }

    private double promptDouble(String message) {
        while (true) {
            try {
                return Double.parseDouble(prompt(message).trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Please enter a valid number.");
            }
        }
    }

    private LocalDate promptDate(String message) {
        while (true) {
            try {
                return LocalDate.parse(prompt(message).trim(), DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("  ⚠  Invalid format. Use yyyy-MM-dd (e.g. 2003-07-15).");
            }
        }
    }

    private void goodbye() {
        System.out.println();
        TableFormatter.printDivider(WIDTH);
        System.out.println(TableFormatter.center("Thank you for using SMS. Goodbye!", WIDTH));
        TableFormatter.printDivider(WIDTH);
        System.out.println();
    }
}
