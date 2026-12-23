package com.wipro.marksservice.util;

/** One place for the grading rules (they were duplicated before the code review). */
public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static String grade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}
