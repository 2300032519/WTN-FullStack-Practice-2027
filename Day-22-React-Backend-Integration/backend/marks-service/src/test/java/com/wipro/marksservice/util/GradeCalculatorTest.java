package com.wipro.marksservice.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    // Each line is: marks, expected grade. The boundaries (90, 80, ...) are the interesting cases.
    @ParameterizedTest
    @CsvSource({
            "100, A+", "90, A+", "89.99, A", "80, A", "79.99, B", "70, B",
            "69.99, C", "60, C", "59.99, D", "50, D", "49.99, F", "0, F"
    })
    void gradeBoundaries(double marks, String expectedGrade) {
        assertEquals(expectedGrade, GradeCalculator.grade(marks));
    }

    @Test
    void typicalValue() {
        assertEquals("A", GradeCalculator.grade(88));
    }
}
