package com.wipro.marksservice.dto;

public record MarksResponse(
        Long marksId,
        Long studentId,
        Long courseId,
        double marks,
        String grade) {
}
