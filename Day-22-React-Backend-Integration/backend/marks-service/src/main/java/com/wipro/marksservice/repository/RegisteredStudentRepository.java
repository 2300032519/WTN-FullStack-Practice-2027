package com.wipro.marksservice.repository;

import com.wipro.marksservice.entity.RegisteredStudent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegisteredStudentRepository extends JpaRepository<RegisteredStudent, Long> {

    boolean existsByStudentId(Long studentId);

    long deleteByStudentId(Long studentId);
}
