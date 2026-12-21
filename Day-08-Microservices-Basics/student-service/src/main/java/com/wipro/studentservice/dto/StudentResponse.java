package com.wipro.studentservice.dto;

public record StudentResponse(
        Long studentId,
        String studentName,
        String email,
        Long departmentId,
        String departmentName) {
}
