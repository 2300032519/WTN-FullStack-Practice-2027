package com.wipro.courseservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @NotBlank(message = "Course name cannot be empty") String courseName,
        @Min(value = 1, message = "Credits must be at least 1") @Max(value = 10, message = "Credits must not be more than 10") int credits,
        @NotNull(message = "departmentId is required") Long departmentId) {
}
