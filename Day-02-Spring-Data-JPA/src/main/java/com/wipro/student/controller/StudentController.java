package com.wipro.student.controller;

import com.wipro.student.entity.Student;
import com.wipro.student.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Day 2: same REST endpoints as Day 1, but data is now stored in MySQL
 * through StudentRepository (Spring Data JPA) instead of an in-memory list.
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    // Constructor injection: Spring supplies the repository implementation
    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        student.setStudentId(null); // let the database generate the id
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(student));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setStudentName(updated.getStudentName());
                    existing.setDepartment(updated.getDepartment());
                    existing.setEmail(updated.getEmail());
                    existing.setMarks(updated.getMarks());
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Custom repository methods (Exercise 2) ----

    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(@PathVariable String department) {
        return repository.findByDepartment(department);
    }

    @GetMapping("/name/{name}")
    public List<Student> getByName(@PathVariable String name) {
        return repository.findByStudentName(name);
    }

    @GetMapping("/marks/greater-than/{marks}")
    public List<Student> getByMarksGreaterThan(@PathVariable double marks) {
        return repository.findByMarksGreaterThan(marks);
    }
}
