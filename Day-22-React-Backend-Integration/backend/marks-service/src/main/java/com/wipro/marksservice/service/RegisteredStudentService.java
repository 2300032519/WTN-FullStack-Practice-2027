package com.wipro.marksservice.service;

import com.wipro.marksservice.entity.RegisteredStudent;
import com.wipro.marksservice.event.StudentRegisteredEvent;
import com.wipro.marksservice.repository.MarksRepository;
import com.wipro.marksservice.repository.RegisteredStudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class RegisteredStudentService {

    private static final Logger log = LoggerFactory.getLogger(RegisteredStudentService.class);

    private final RegisteredStudentRepository repository;
    private final MarksRepository marksRepository;

    public RegisteredStudentService(RegisteredStudentRepository repository, MarksRepository marksRepository) {
        this.repository = repository;
        this.marksRepository = marksRepository;
    }

    /** Idempotent: Kafka can deliver a message more than once, so a student is stored only once. */
    @Transactional
    public void openMarksSheet(StudentRegisteredEvent event) {
        if (repository.existsByStudentId(event.studentId())) {
            log.info("Student {} already known, event ignored", event.studentId());
            return;
        }
        repository.save(new RegisteredStudent(event.studentId(), event.studentName(), event.departmentName(),
                event.registeredAt(), Instant.now().toString()));
        log.info("Marks sheet opened for student {} ({})", event.studentId(), event.studentName());
    }

    /** Day 22: the student was deleted in the Student Service, so their marks sheet and marks are removed here. */
    @Transactional
    public void closeMarksSheet(StudentRegisteredEvent event) {
        long marks = marksRepository.deleteByStudentId(event.studentId());
        long sheets = repository.deleteByStudentId(event.studentId());
        log.info("Student {} deleted: removed {} marks and {} marks sheet", event.studentId(), marks, sheets);
    }

    public List<RegisteredStudent> getAll() {
        return repository.findAll();
    }
}
