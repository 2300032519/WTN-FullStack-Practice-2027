package com.wipro.student.exception;

public class InvalidMarksException extends RuntimeException {

    public InvalidMarksException(double marks) {
        super("Invalid marks: " + marks + ". Marks must be between 0 and 100");
    }
}
