package com.wipro.student.controller;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.ErrorResponse;
import com.wipro.student.repository.StudentRepository;
import com.wipro.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Create, read, update and delete students, plus search, paging and reports")
@ApiResponse(responseCode = "500", description = "Unexpected server error",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class StudentController {

    private static final Set<String> SORTABLE_FIELDS = Set.of("studentId", "studentName", "marks", "email");

    private final StudentService service;
    private final StudentRepository repository;

    public StudentController(StudentService service, StudentRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    // ===================== GET APIs =====================

    @Operation(summary = "Get all students", description = "Returns every student with address, department and courses.")
    @ApiResponse(responseCode = "200", description = "List of students (may be empty)")
    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @Operation(summary = "Get a student by id", description = "Returns one student, or 404 if the id does not exist.")
    @ApiResponse(responseCode = "200", description = "Student found")
    @ApiResponse(responseCode = "400", description = "The id is not a number",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public Student getStudentById(
            @Parameter(description = "Id of the student", example = "1") @PathVariable Long id) {
        return service.getStudentById(id);
    }

    @Operation(summary = "Get students page by page, with sorting",
            description = "Pagination starts at page 0. sortBy can be studentId, studentName, marks or email.")
    @ApiResponse(responseCode = "200", description = "One page of students (content + page metadata)")
    @GetMapping("/page")
    public PagedModel<Student> getStudentsPage(
            @Parameter(description = "Page number, starting from 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of students per page (1 to 50)", example = "5")
            @RequestParam(defaultValue = "5") int size,
            @Parameter(description = "Field to sort by", example = "marks")
            @RequestParam(defaultValue = "studentId") String sortBy,
            @Parameter(description = "Sort direction: asc or desc", example = "desc")
            @RequestParam(defaultValue = "asc") String direction) {
        return new PagedModel<>(repository.findAll(
                PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction))));
    }

    @Operation(summary = "Get all students sorted by name")
    @ApiResponse(responseCode = "200", description = "Students sorted by name")
    @GetMapping("/sorted/name")
    public List<Student> sortByName(
            @Parameter(description = "asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return repository.findAll(buildSort("studentName", direction));
    }

    @Operation(summary = "Get all students sorted by marks")
    @ApiResponse(responseCode = "200", description = "Students sorted by marks")
    @GetMapping("/sorted/marks")
    public List<Student> sortByMarks(
            @Parameter(description = "asc or desc", example = "desc")
            @RequestParam(defaultValue = "desc") String direction) {
        return repository.findAll(buildSort("marks", direction));
    }

    @Operation(summary = "Get the students of one department, page by page")
    @ApiResponse(responseCode = "200", description = "One page of the department's students")
    @GetMapping("/page/department/{name}")
    public PagedModel<Student> getDepartmentPage(
            @Parameter(description = "Department name", example = "CSE") @PathVariable String name,
            @Parameter(description = "Page number, starting from 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of students per page (1 to 50)", example = "5")
            @RequestParam(defaultValue = "5") int size,
            @Parameter(description = "Field to sort by", example = "studentName")
            @RequestParam(defaultValue = "studentName") String sortBy,
            @Parameter(description = "asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        return new PagedModel<>(repository.findByDepartment_Name(name,
                PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sortBy, direction))));
    }

    @Operation(summary = "Find students by department name")
    @ApiResponse(responseCode = "200", description = "Matching students (may be empty)")
    @GetMapping("/department/{name}")
    public List<Student> getByDepartment(
            @Parameter(description = "Department name", example = "CSE") @PathVariable String name) {
        return repository.findByDepartment_Name(name);
    }

    @Operation(summary = "Find students by exact name")
    @ApiResponse(responseCode = "200", description = "Matching students (may be empty)")
    @GetMapping("/name/{name}")
    public List<Student> getByName(
            @Parameter(description = "Student name", example = "Himasri") @PathVariable String name) {
        return repository.findByStudentName(name);
    }

    @Operation(summary = "Find students scoring more than the given marks")
    @ApiResponse(responseCode = "200", description = "Matching students (may be empty)")
    @GetMapping("/marks/greater-than/{marks}")
    public List<Student> getByMarksGreaterThan(
            @Parameter(description = "Lower limit (exclusive)", example = "80") @PathVariable double marks) {
        return repository.findByMarksGreaterThan(marks);
    }

    @Operation(summary = "JPQL: students with marks in a range", description = "Highest marks first.")
    @ApiResponse(responseCode = "200", description = "Students whose marks are between min and max")
    @GetMapping("/jpql/marks-range")
    public List<Student> marksRange(
            @Parameter(description = "Minimum marks", example = "70") @RequestParam double min,
            @Parameter(description = "Maximum marks", example = "90") @RequestParam double max) {
        return repository.getStudentsInMarksRange(min, max);
    }

    @Operation(summary = "JPQL: students enrolled in a course")
    @ApiResponse(responseCode = "200", description = "Students enrolled in the course (may be empty)")
    @GetMapping("/jpql/course/{courseName}")
    public List<Student> byCourseName(
            @Parameter(description = "Course name", example = "Java Programming") @PathVariable String courseName) {
        return repository.getStudentsByCourseName(courseName);
    }

    @Operation(summary = "JPQL: average marks of all students")
    @ApiResponse(responseCode = "200", description = "The average, for example {\"averageMarks\": 79.2}")
    @GetMapping("/jpql/average-marks")
    public Map<String, Double> averageMarks() {
        Map<String, Double> result = new HashMap<>();
        result.put("averageMarks", repository.getAverageMarks());
        return result;
    }

    @Operation(summary = "JPQL: number of students in each department")
    @ApiResponse(responseCode = "200", description = "One entry per department with its student count")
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

    // ===================== POST APIs =====================

    @Operation(summary = "Create a student",
            description = "Validates the body (name not empty, valid email, marks 0-100). "
                    + "A nested address is saved with the student. Pass departmentId to put the student in a department.")
    @ApiResponse(responseCode = "201", description = "Student created")
    @ApiResponse(responseCode = "400", description = "Validation failed, malformed JSON or invalid marks",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "departmentId does not exist",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "A student with this email already exists",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody Student student,
            @Parameter(description = "Optional department to assign", example = "1")
            @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(student, departmentId));
    }

    @Operation(summary = "Enroll a student in a course", description = "Adds a row to the student_course join table.")
    @ApiResponse(responseCode = "200", description = "Student with the updated course list")
    @ApiResponse(responseCode = "404", description = "Student or course not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{studentId}/courses/{courseId}")
    public Student enrollCourse(
            @Parameter(description = "Id of the student", example = "1") @PathVariable Long studentId,
            @Parameter(description = "Id of the course", example = "2") @PathVariable Long courseId) {
        return service.enrollCourse(studentId, courseId);
    }

    // ===================== PUT / PATCH APIs =====================

    @Operation(summary = "Update a student", description = "Replaces name, email, marks and (if sent) address.")
    @ApiResponse(responseCode = "200", description = "Student updated")
    @ApiResponse(responseCode = "400", description = "Validation failed or malformed JSON",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Email belongs to another student",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public Student updateStudent(
            @Parameter(description = "Id of the student", example = "1") @PathVariable Long id,
            @Valid @RequestBody Student student) {
        return service.updateStudent(id, student);
    }

    @Operation(summary = "Assign a student to a department")
    @ApiResponse(responseCode = "200", description = "Student with the new department")
    @ApiResponse(responseCode = "404", description = "Student or department not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{studentId}/department/{departmentId}")
    public Student assignDepartment(
            @Parameter(description = "Id of the student", example = "1") @PathVariable Long studentId,
            @Parameter(description = "Id of the department", example = "1") @PathVariable Long departmentId) {
        return service.assignDepartment(studentId, departmentId);
    }

    @Operation(summary = "Update only the marks of a student",
            description = "Marks must be between 0 and 100, otherwise InvalidMarksException (400).")
    @ApiResponse(responseCode = "200", description = "Marks updated")
    @ApiResponse(responseCode = "400", description = "Marks outside 0-100",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}/marks")
    public Student updateMarks(
            @Parameter(description = "Id of the student", example = "1") @PathVariable Long id,
            @Parameter(description = "New marks (0 to 100)", example = "92") @RequestParam double marks) {
        return service.updateMarks(id, marks);
    }

    // ===================== DELETE API =====================

    @Operation(summary = "Delete a student", description = "Also deletes the student's address.")
    @ApiResponse(responseCode = "204", description = "Student deleted, no content returned")
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Id of the student", example = "8") @PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== helpers =====================

    private Sort buildSort(String sortBy, String direction) {
        String field = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "studentId";
        return "desc".equalsIgnoreCase(direction) ? Sort.by(field).descending() : Sort.by(field).ascending();
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
