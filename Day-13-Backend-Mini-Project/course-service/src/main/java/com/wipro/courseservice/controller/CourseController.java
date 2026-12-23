package com.wipro.courseservice.controller;

import com.wipro.courseservice.dto.CourseRequest;
import com.wipro.courseservice.dto.CourseResponse;
import com.wipro.courseservice.service.CourseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@Tag(name = "Courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<CourseResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        return service.getCourse(id);
    }

    @GetMapping("/department/{departmentId}")
    public List<CourseResponse> getByDepartment(@PathVariable Long departmentId) {
        return service.getByDepartment(departmentId);
    }
}
