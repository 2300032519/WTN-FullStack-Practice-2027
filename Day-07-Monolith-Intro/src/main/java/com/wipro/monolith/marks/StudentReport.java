package com.wipro.monolith.marks;

import java.util.List;

/** Report that combines data from the Student, Department, Course and Marks modules. */
public record StudentReport(
        Long studentId,
        String studentName,
        String departmentName,
        List<MarksResponse> subjects,
        double average,
        String overallGrade) {
}
