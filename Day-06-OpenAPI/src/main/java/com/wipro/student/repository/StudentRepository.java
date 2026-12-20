package com.wipro.student.repository;

import com.wipro.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // ---- Used for duplicate checks (Day 4) ----
    boolean existsByEmail(String email);

    Optional<Student> findByEmail(String email);

    // ---- Day 2 derived queries (department is now an entity, so we navigate department.name) ----
    List<Student> findByDepartment_Name(String name);

    List<Student> findByStudentName(String studentName);

    List<Student> findByMarksGreaterThan(double marks);

    // ---- Pagination: students of one department, page by page ----
    Page<Student> findByDepartment_Name(String name, Pageable pageable);

    // ---- Custom JPQL queries (Exercise 3) ----
    // JPQL uses entity/field names (Student, s.marks), not table/column names.

    @Query("SELECT s FROM Student s WHERE s.marks BETWEEN :min AND :max ORDER BY s.marks DESC")
    List<Student> getStudentsInMarksRange(@Param("min") double min, @Param("max") double max);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseName = :courseName")
    List<Student> getStudentsByCourseName(@Param("courseName") String courseName);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseId = :courseId")
    List<Student> getStudentsByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT s FROM Student s WHERE s.department.departmentId = :departmentId")
    List<Student> getStudentsByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT AVG(s.marks) FROM Student s")
    Double getAverageMarks();

    @Query("SELECT s.department.name, COUNT(s) FROM Student s GROUP BY s.department.name")
    List<Object[]> countStudentsByDepartment();
}
