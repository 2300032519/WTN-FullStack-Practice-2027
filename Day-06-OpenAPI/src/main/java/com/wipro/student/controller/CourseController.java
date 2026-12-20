package com.wipro.student.controller;

import com.wipro.student.entity.Course;
import com.wipro.student.entity.Student;
import com.wipro.student.exception.ErrorResponse;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@Tag(name = "Courses", description = "Manage courses and see enrolled students")
public class CourseController {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public CourseController(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Operation(summary = "Get all courses")
    @ApiResponse(responseCode = "200", description = "List of courses")
    @GetMapping
    public List<Course> getAll() {
        return courseRepository.findAll();
    }

    @Operation(summary = "Create a course")
    @ApiResponse(responseCode = "201", description = "Course created")
    @PostMapping
    public ResponseEntity<Course> create(@RequestBody Course course) {
        course.setCourseId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepository.save(course));
    }

    @Operation(summary = "Get the students enrolled in a course", description = "Many-to-Many relationship.")
    @ApiResponse(responseCode = "200", description = "Enrolled students (may be empty)")
    @ApiResponse(responseCode = "404", description = "Course not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> getStudents(
            @Parameter(description = "Id of the course", example = "1") @PathVariable Long id) {
        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentRepository.getStudentsByCourseId(id));
    }
}
