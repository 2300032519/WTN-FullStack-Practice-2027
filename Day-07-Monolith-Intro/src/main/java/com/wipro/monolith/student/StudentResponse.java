package com.wipro.monolith.student;

public record StudentResponse(
        Long studentId,
        String studentName,
        String email,
        Long departmentId,
        String departmentName) {
}
