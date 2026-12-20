package com.wipro.student.controller;

import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.exception.ErrorResponse;
import com.wipro.student.repository.DepartmentRepository;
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
@RequestMapping("/departments")
@Tag(name = "Departments", description = "Manage departments and see their students")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public DepartmentController(DepartmentRepository departmentRepository, StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    @Operation(summary = "Get all departments")
    @ApiResponse(responseCode = "200", description = "List of departments")
    @GetMapping
    public List<Department> getAll() {
        return departmentRepository.findAll();
    }

    @Operation(summary = "Create a department")
    @ApiResponse(responseCode = "201", description = "Department created")
    @PostMapping
    public ResponseEntity<Department> create(@RequestBody Department department) {
        department.setDepartmentId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentRepository.save(department));
    }

    @Operation(summary = "Get the students of a department", description = "One-to-Many relationship.")
    @ApiResponse(responseCode = "200", description = "Students of the department (may be empty)")
    @ApiResponse(responseCode = "404", description = "Department not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> getStudents(
            @Parameter(description = "Id of the department", example = "1") @PathVariable Long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentRepository.getStudentsByDepartmentId(id));
    }
}
