package com.wipro.marksservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record MarksRequest(
        @NotNull(message = "studentId is required") Long studentId,
        @NotNull(message = "courseId is required") Long courseId,
        @DecimalMin(value = "0.0", message = "Marks must be at least 0")
        @DecimalMax(value = "100.0", message = "Marks must not be more than 100") double marks) {
}
