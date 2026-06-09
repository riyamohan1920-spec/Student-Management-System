package com.sms.repository;

import com.sms.model.Student;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * File-backed, in-memory implementation of StudentRepository.
 * Data is persisted to a CSV file so records survive application restarts.
 */
public class FileStudentRepository implements StudentRepository {

    private static final String DATA_FILE = "data/students.csv";
    private static final String HEADER =
            "studentId,firstName,lastName,email,phone,dateOfBirth,course,year";

    private final Map<String, Student> store = new LinkedHashMap<>();

    public FileStudentRepository() {
        new File("data").mkdirs();
        loadFromFile();
    }

    // ── CRUD ────────────────────────────────────────────────────────────────

    @Override
    public void save(Student student) {
        store.put(student.getStudentId(), student);
        saveToFile();
    }

    @Override
    public Optional<Student> findById(String studentId) {
        return Optional.ofNullable(store.get(studentId.toUpperCase()));
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Student> findByCourse(String course) {
        return store.values().stream()
                .filter(s -> s.getCourse().equalsIgnoreCase(course))
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> findByName(String name) {
        String lower = name.toLowerCase();
        return store.values().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    @Override
    public void update(Student student) {
        store.put(student.getStudentId(), student);
        saveToFile();
    }

    @Override
    public boolean delete(String studentId) {
        boolean removed = store.remove(studentId.toUpperCase()) != null;
        if (removed) saveToFile();
        return removed;
    }

    @Override
    public boolean existsById(String studentId) {
        return store.containsKey(studentId.toUpperCase());
    }

    @Override
    public int count() {
        return store.size();
    }

    // ── File I/O ────────────────────────────────────────────────────────────

    @Override
    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            pw.println(HEADER);
            for (Student s : store.values()) {
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%d%n",
                        s.getStudentId(), s.getFirstName(), s.getLastName(),
                        s.getEmail(), s.getPhone(), s.getDateOfBirth(),
                        s.getCourse(), s.getYear());
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not save data: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;

                Student s = new Student(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        LocalDate.parse(parts[5].trim()),
                        parts[6].trim(),
                        Integer.parseInt(parts[7].trim())
                );
                store.put(s.getStudentId(), s);
            }
        } catch (Exception e) {
            System.err.println("[WARN] Could not load data file: " + e.getMessage());
        }
    }
}
