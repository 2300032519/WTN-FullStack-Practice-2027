package com.wipro.studentservice.event;

import com.wipro.studentservice.config.KafkaTopicConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Kafka PRODUCER (Exercises 3 and 4).
 *
 * StudentService publishes a Spring event inside its database transaction. This listener runs only AFTER
 * the transaction has committed, so no message is sent for a student that was rolled back.
 * Kafka problems are logged and never make the registration fail.
 */
@Component
public class StudentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StudentEventPublisher.class);

    private final KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;

    public StudentEventPublisher(KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onStudentRegistered(StudentRegisteredEvent event) {
        try {
            // key = studentId: events of the same student always go to the same partition, in order
            kafkaTemplate.send(KafkaTopicConfig.STUDENT_EVENTS_TOPIC, String.valueOf(event.studentId()), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Could not publish {} for student {}: {}", event.eventType(), event.studentId(), error.toString());
                        } else {
                            log.info("Published {} for student {} to topic {} (partition {}, offset {})",
                                    event.eventType(), event.studentId(), KafkaTopicConfig.STUDENT_EVENTS_TOPIC,
                                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Kafka is not reachable, event for student {} was not published: {}", event.studentId(), e.toString());
        }
    }
}
