package com.wipro.student.repository;

import com.wipro.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Spring Data JPA builds the SQL from the method name:
    // SELECT * FROM students WHERE department = ?
    List<Student> findByDepartment(String department);

    // SELECT * FROM students WHERE student_name = ?
    List<Student> findByStudentName(String studentName);

    // SELECT * FROM students WHERE marks > ?
    List<Student> findByMarksGreaterThan(double marks);
}
