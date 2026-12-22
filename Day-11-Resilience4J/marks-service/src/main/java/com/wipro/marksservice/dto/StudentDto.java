package com.wipro.marksservice.dto;

/** The part of the Student Service's student JSON that this service needs. */
public record StudentDto(Long studentId, String studentName, String email, Long departmentId, String departmentName) {
}
