package com.wipro.studentservice.dto;

import java.util.List;

/**
 * A student with the courses offered by the student's department.
 * courseServiceAvailable = false means the answer came from the fallback (Course Service is down).
 */
public record StudentCoursesResponse(
        Long studentId,
        String studentName,
        String departmentName,
        List<CourseDto> courses,
        boolean courseServiceAvailable,
        String message) {
}
