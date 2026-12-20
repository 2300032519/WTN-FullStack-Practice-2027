package com.wipro.student.controller;

import com.wipro.student.entity.Student;
import com.wipro.student.repository.StudentRepository;
import com.wipro.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("studentId", "studentName", "marks", "email");

    private final StudentService service;
    private final StudentRepository repository;

    public StudentController(StudentService service, StudentRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    // ================= CRUD: now goes through the service; errors become exceptions =================

    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return service.getStudentById(id); // throws StudentNotFoundException -> 404
    }

    // @Valid runs the annotations on Student (@NotBlank, @Email, @DecimalMin/@DecimalMax).
    // If any fail, MethodArgumentNotValidException is thrown -> 400 with fieldErrors.
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student,
                                                 @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(student, departmentId));
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        return service.updateStudent(id, student);
    }

    // PATCH /students/1/marks?marks=92  (not covered by @Valid, so the service rule throws InvalidMarksException)
    @PatchMapping("/{id}/marks")
    public Student updateMarks(@PathVariable Long id, @RequestParam double marks) {
        return service.updateMarks(id, marks);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // ================= Relationships =================

    @PutMapping("/{studentId}/department/{departmentId}")
    public Student assignDepartment(@PathVariable Long studentId, @PathVariable Long departmentId) {
        return service.assignDepartment(studentId, departmentId);
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    public Student enrollCourse(@PathVariable Long studentId, @PathVariable Long courseId) {
        return service.enrollCourse(studentId, courseId);
    }

    // ================= Pagination and sorting (Day 3) =================

    @GetMapping("/page")
    public Page<Student> getStudentsPage(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "5") int size,
                                         @RequestParam(defaultValue = "studentId") String sortBy,
                                         @RequestParam(defaultValue = "asc") String direction) {
        return repository.findAll(PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction)));
    }

    @GetMapping("/sorted/name")
    public List<Student> sortByName(@RequestParam(defaultValue = "asc") String direction) {
        return repository.findAll(buildSort("studentName", direction));
    }

    @GetMapping("/sorted/marks")
    public List<Student> sortByMarks(@RequestParam(defaultValue = "desc") String direction) {
        return repository.findAll(buildSort("marks", direction));
    }

    @GetMapping("/page/department/{name}")
    public Page<Student> getDepartmentPage(@PathVariable String name,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "5") int size,
                                           @RequestParam(defaultValue = "studentName") String sortBy,
                                           @RequestParam(defaultValue = "asc") String direction) {
        return repository.findByDepartment_Name(name,
                PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction)));
    }

    // ================= Derived queries =================

    @GetMapping("/department/{name}")
    public List<Student> getByDepartment(@PathVariable String name) {
        return repository.findByDepartment_Name(name);
    }

    @GetMapping("/name/{name}")
    public List<Student> getByName(@PathVariable String name) {
        return repository.findByStudentName(name);
    }

    @GetMapping("/marks/greater-than/{marks}")
    public List<Student> getByMarksGreaterThan(@PathVariable double marks) {
        return repository.findByMarksGreaterThan(marks);
    }

    // ================= JPQL queries (Day 3) =================

    @GetMapping("/jpql/marks-range")
    public List<Student> marksRange(@RequestParam double min, @RequestParam double max) {
        return repository.getStudentsInMarksRange(min, max);
    }

    @GetMapping("/jpql/course/{courseName}")
    public List<Student> byCourseName(@PathVariable String courseName) {
        return repository.getStudentsByCourseName(courseName);
    }

    @GetMapping("/jpql/average-marks")
    public Map<String, Double> averageMarks() {
        Map<String, Double> result = new HashMap<>();
        result.put("averageMarks", repository.getAverageMarks());
        return result;
    }

    @GetMapping("/jpql/count-by-department")
    public List<Map<String, Object>> countByDepartment() {
        return repository.countStudentsByDepartment().stream()
                .map(row -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("department", row[0]);
                    m.put("count", row[1]);
                    return m;
                })
                .toList();
    }

    // ================= helpers =================

    private Sort buildSort(String sortBy, String direction) {
        String field = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "studentId";
        return "desc".equalsIgnoreCase(direction) ? Sort.by(field).descending() : Sort.by(field).ascending();
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
