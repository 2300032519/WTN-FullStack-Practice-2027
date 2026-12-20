package com.wipro.monolith.marks;

public record MarksResponse(
        Long marksId,
        Long studentId,
        String studentName,
        Long courseId,
        String courseName,
        double marks,
        String grade) {
}
