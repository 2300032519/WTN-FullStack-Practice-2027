package com.wipro.studentservice.controller;

import com.wipro.studentservice.dto.StudentRequest;
import com.wipro.studentservice.dto.StudentCoursesResponse;
import com.wipro.studentservice.dto.StudentResponse;
import com.wipro.studentservice.service.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@Tag(name = "Students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService service;

    @Value("${server.port}")
    private String port;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<StudentResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        // This log line shows WHICH instance answered (useful when two instances run, Day 9)
        log.info("GET /students/{} handled by the instance running on port {}", id, port);
        return service.getStudent(id);
    }

    // Calls the Course Service. If it is down, the circuit breaker fallback answers instead of an error.
    @GetMapping("/{id}/courses")
    public StudentCoursesResponse getCourses(@PathVariable Long id) {
        return service.getStudentCourses(id);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return service.update(id, request);
    }
}
