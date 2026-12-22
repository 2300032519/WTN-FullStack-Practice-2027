package com.wipro.studentservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import com.wipro.studentservice.client.CourseClient;
import com.wipro.studentservice.dto.CourseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The only place that calls the Course Service. It is a separate bean on purpose: the circuit breaker
 * works through a Spring proxy, so the annotated method must be called from ANOTHER bean.
 *
 * Circuit breaker states:
 *   CLOSED    - normal, calls go through; failures are counted
 *   OPEN      - too many failures: calls are NOT made, the fallback answers immediately
 *   HALF_OPEN - after the wait time a few trial calls are allowed; success closes the circuit, failure opens it again
 */
@Component
public class CourseGateway {

    private static final Logger log = LoggerFactory.getLogger(CourseGateway.class);

    private final CourseClient courseClient;

    public CourseGateway(CourseClient courseClient) {
        this.courseClient = courseClient;
    }

    @CircuitBreaker(name = "courseService", fallbackMethod = "coursesFallback")
    public CoursesResult getCoursesByDepartment(Long departmentId) {
        List<CourseDto> courses = courseClient.getCoursesByDepartment(departmentId);
        return new CoursesResult(courses, true, "OK");
    }

    // Same parameters as the method above plus the exception that caused the fallback
    private CoursesResult coursesFallback(Long departmentId, Throwable cause) {
        log.warn("Fallback used for department {} because: {}", departmentId, cause.toString());
        return new CoursesResult(List.of(), false,
                "Course Service is currently unavailable. Showing student details only.");
    }

    public record CoursesResult(List<CourseDto> courses, boolean available, String message) {
    }
}
