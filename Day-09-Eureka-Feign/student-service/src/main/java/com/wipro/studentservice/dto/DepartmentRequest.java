package com.wipro.studentservice.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "Department name cannot be empty") String name) {
}
