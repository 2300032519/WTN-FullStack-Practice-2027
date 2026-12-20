package com.wipro.monolith.department;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "Department name cannot be empty") String name) {
}
