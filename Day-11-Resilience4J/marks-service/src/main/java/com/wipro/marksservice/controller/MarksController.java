package com.wipro.marksservice.controller;

import com.wipro.marksservice.dto.MarksRequest;
import com.wipro.marksservice.dto.MarksResponse;
import com.wipro.marksservice.dto.MarksUpdateRequest;
import com.wipro.marksservice.dto.StudentReport;
import com.wipro.marksservice.service.MarksService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/marks")
@Tag(name = "Marks")
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MarksResponse> add(@Valid @RequestBody MarksRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(request));
    }

    @GetMapping
    public List<MarksResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/student/{studentId}")
    public List<MarksResponse> getByStudent(@PathVariable Long studentId) {
        return service.getByStudent(studentId);
    }

    @GetMapping("/student/{studentId}/report")
    public StudentReport getReport(@PathVariable Long studentId) {
        return service.getReport(studentId);
    }

    @GetMapping("/course/{courseId}")
    public List<MarksResponse> getByCourse(@PathVariable Long courseId) {
        return service.getByCourse(courseId);
    }

    @PutMapping("/{marksId}")
    public MarksResponse update(@PathVariable Long marksId, @Valid @RequestBody MarksUpdateRequest request) {
        return service.updateMarks(marksId, request);
    }
}
