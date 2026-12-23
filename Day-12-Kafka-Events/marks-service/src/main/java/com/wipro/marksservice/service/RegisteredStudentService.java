package com.wipro.marksservice.service;

import com.wipro.marksservice.entity.RegisteredStudent;
import com.wipro.marksservice.event.StudentRegisteredEvent;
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

    public RegisteredStudentService(RegisteredStudentRepository repository) {
        this.repository = repository;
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

    public List<RegisteredStudent> getAll() {
        return repository.findAll();
    }
}
