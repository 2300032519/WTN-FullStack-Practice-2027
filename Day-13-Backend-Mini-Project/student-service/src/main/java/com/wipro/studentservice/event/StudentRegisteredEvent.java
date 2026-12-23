package com.wipro.studentservice.event;

/**
 * Message sent to the "student-events" topic when a student is registered.
 * The Marks Service has its own copy of this class (same field names): services share the JSON, not the Java class.
 */
public record StudentRegisteredEvent(
        String eventType,
        Long studentId,
        String studentName,
        String email,
        Long departmentId,
        String departmentName,
        String registeredAt) {

    public static final String TYPE = "STUDENT_REGISTERED";
}
