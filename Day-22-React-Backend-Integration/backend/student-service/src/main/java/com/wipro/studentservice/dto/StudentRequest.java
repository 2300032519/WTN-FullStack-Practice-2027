package com.wipro.studentservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentRequest(
        @NotBlank(message = "Student name cannot be empty") String studentName,
        @NotBlank(message = "Email cannot be empty") @Email(message = "Email must be a valid email address") String email,
        @NotNull(message = "departmentId is required") Long departmentId) {
}
