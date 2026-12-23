package com.wipro.marksservice.repository;

import com.wipro.marksservice.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Marks> findByStudentId(Long studentId);

    List<Marks> findByCourseId(Long courseId);
}
