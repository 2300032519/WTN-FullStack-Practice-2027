package com.wipro.monolith.course;

public record CourseResponse(
        Long courseId,
        String courseName,
        int credits,
        Long departmentId,
        String departmentName) {
}
