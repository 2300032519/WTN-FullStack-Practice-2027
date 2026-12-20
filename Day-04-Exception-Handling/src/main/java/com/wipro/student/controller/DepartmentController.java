package com.wipro.student.controller;

import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public DepartmentController(DepartmentRepository departmentRepository, StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public List<Department> getAll() {
        return departmentRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Department> create(@RequestBody Department department) {
        department.setDepartmentId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentRepository.save(department));
    }

    // One-to-Many: all students of one department
    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> getStudents(@PathVariable Long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentRepository.getStudentsByDepartmentId(id));
    }
}
