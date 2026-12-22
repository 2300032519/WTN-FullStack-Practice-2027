package com.wipro.marksservice.dto;

import java.util.List;

/** Built from data of three services: Student Service, Course Service and this Marks Service. */
public record StudentReport(
        Long studentId,
        String studentName,
        String departmentName,
        List<SubjectMarks> subjects,
        double average,
        String overallGrade) {
}
