package com.wipro.student.controller;

import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import com.wipro.student.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/students")
public class StudentController {

    // Only these fields may be used for sorting (protects against invalid property names)
    private static final Set<String> SORTABLE_FIELDS = Set.of("studentId", "studentName", "marks", "email");

    private final StudentRepository repository;
    private final DepartmentRepository departmentRepository;
    private final StudentService service;

    public StudentController(StudentRepository repository,
                             DepartmentRepository departmentRepository,
                             StudentService service) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.service = service;
    }

    // ================= Basic CRUD (as Day 2) =================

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

    // The request body may include a nested "address" (saved automatically via cascade).
    // Optionally pass ?departmentId=1 to put the student in a department.
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student,
                                                 @RequestParam(required = false) Long departmentId) {
        student.setStudentId(null);
        if (departmentId != null) {
            Optional<Department> department = departmentRepository.findById(departmentId);
            if (department.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            student.setDepartment(department.get());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(student));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setStudentName(updated.getStudentName());
                    existing.setEmail(updated.getEmail());
                    existing.setMarks(updated.getMarks());
                    if (updated.getAddress() != null) {
                        existing.setAddress(updated.getAddress());
                    }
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

    // ================= Relationships (Exercise 2) =================

    // Many-to-One
    @PutMapping("/{studentId}/department/{departmentId}")
    public ResponseEntity<Student> assignDepartment(@PathVariable Long studentId,
                                                    @PathVariable Long departmentId) {
        return service.assignDepartment(studentId, departmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Many-to-Many
    @PostMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Student> enrollCourse(@PathVariable Long studentId,
                                                @PathVariable Long courseId) {
        return service.enrollCourse(studentId, courseId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ================= Pagination and sorting (Exercise 1) =================

    // GET /students/page?page=0&size=5&sortBy=marks&direction=desc
    @GetMapping("/page")
    public Page<Student> getStudentsPage(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "5") int size,
                                         @RequestParam(defaultValue = "studentId") String sortBy,
                                         @RequestParam(defaultValue = "asc") String direction) {
        return repository.findAll(PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction)));
    }

    // GET /students/sorted/name?direction=asc
    @GetMapping("/sorted/name")
    public List<Student> sortByName(@RequestParam(defaultValue = "asc") String direction) {
        return repository.findAll(buildSort("studentName", direction));
    }

    // GET /students/sorted/marks?direction=desc
    @GetMapping("/sorted/marks")
    public List<Student> sortByMarks(@RequestParam(defaultValue = "desc") String direction) {
        return repository.findAll(buildSort("marks", direction));
    }

    // GET /students/page/department/CSE?page=0&size=3
    @GetMapping("/page/department/{name}")
    public Page<Student> getDepartmentPage(@PathVariable String name,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "5") int size,
                                           @RequestParam(defaultValue = "studentName") String sortBy,
                                           @RequestParam(defaultValue = "asc") String direction) {
        return repository.findByDepartment_Name(name,
                PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction)));
    }

    // ================= Derived queries (Day 2) =================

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

    // ================= Custom JPQL queries (Exercise 3) =================

    // GET /students/jpql/marks-range?min=70&max=90
    @GetMapping("/jpql/marks-range")
    public List<Student> marksRange(@RequestParam double min, @RequestParam double max) {
        return repository.getStudentsInMarksRange(min, max);
    }

    // GET /students/jpql/course/Java Programming  (use %20 for the space)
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
