package com.wipro.courseservice.dto;

public record CourseResponse(
        Long courseId,
        String courseName,
        int credits,
        Long departmentId,
        String departmentName) {
}
