package com.wipro.marksservice.event;

/** The Marks Service's own copy of the event: only the JSON fields matter, not the Java class of the sender. */
public record StudentRegisteredEvent(
        String eventType,
        Long studentId,
        String studentName,
        String email,
        Long departmentId,
        String departmentName,
        String registeredAt) {
}
