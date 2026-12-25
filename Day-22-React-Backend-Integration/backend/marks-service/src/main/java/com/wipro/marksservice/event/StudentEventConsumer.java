package com.wipro.marksservice.event;

import com.wipro.marksservice.service.RegisteredStudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Kafka CONSUMER (Exercises 5 and 6): receives and displays the student registration event. */
@Component
public class StudentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    private final RegisteredStudentService registeredStudentService;

    public StudentEventConsumer(RegisteredStudentService registeredStudentService) {
        this.registeredStudentService = registeredStudentService;
    }

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void onStudentRegistered(StudentRegisteredEvent event) {
        log.info("RECEIVED from topic student-events: {}", event);
        if ("STUDENT_DELETED".equals(event.eventType())) {
            registeredStudentService.closeMarksSheet(event);
        } else {
            registeredStudentService.openMarksSheet(event);
        }
    }
}
