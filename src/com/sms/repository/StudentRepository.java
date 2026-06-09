package com.sms.repository;

import com.sms.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Student persistence operations.
 */
public interface StudentRepository {

    void save(Student student);

    Optional<Student> findById(String studentId);

    List<Student> findAll();

    List<Student> findByCourse(String course);

    List<Student> findByName(String name);

    void update(Student student);

    boolean delete(String studentId);

    boolean existsById(String studentId);

    int count();

    void saveToFile();

    void loadFromFile();
}
