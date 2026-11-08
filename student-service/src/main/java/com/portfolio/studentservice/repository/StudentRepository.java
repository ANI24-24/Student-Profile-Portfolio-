package com.portfolio.studentservice.repository;

import com.portfolio.studentservice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA writes the implementation at runtime.
 * The method names below are turned into queries automatically.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Student> findByEmailIgnoreCase(String email);

    List<Student> findByDepartmentIgnoreCase(String department);
}
