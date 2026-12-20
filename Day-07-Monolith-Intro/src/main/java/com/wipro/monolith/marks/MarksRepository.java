package com.wipro.monolith.marks;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Marks> findByStudentId(Long studentId);
}
