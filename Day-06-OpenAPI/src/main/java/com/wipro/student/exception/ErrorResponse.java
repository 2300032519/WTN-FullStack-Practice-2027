package com.wipro.student.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The single JSON shape returned for every error, so clients always get the same structure.
 * fieldErrors is only present for validation failures.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response returned for every failed request")
public record ErrorResponse(
        @Schema(description = "When the error happened", example = "2026-12-20T10:15:30.123")
        LocalDateTime timestamp,
        @Schema(description = "HTTP status code", example = "404")
        int status,
        @Schema(description = "HTTP status text", example = "Not Found")
        String error,
        @Schema(description = "What went wrong", example = "Student not found with id: 99")
        String message,
        @Schema(description = "Request path", example = "/students/99")
        String path,
        @Schema(description = "Field-by-field validation messages (only for validation failures)",
                example = "{\"marks\": \"Marks must not be more than 100\"}")
        Map<String, String> fieldErrors) {
}
