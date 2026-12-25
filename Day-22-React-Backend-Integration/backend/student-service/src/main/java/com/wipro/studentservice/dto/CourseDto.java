package com.wipro.studentservice.dto;

/** The part of the Course Service's course JSON that this service needs. */
public record CourseDto(Long courseId, String courseName, int credits, Long departmentId, String departmentName) {
}
