package com.wipro.studentservice.repository;

import com.wipro.studentservice.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    Optional<Student> findByEmail(String email);

    // Day 22: search (the name OR the email contains the text, ignoring upper / lower case)
    List<Student> findByStudentNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
}
