package com.wipro.monolith.marks;

import com.wipro.monolith.common.DuplicateResourceException;
import com.wipro.monolith.common.ResourceNotFoundException;
import com.wipro.monolith.course.CourseResponse;
import com.wipro.monolith.course.CourseService;
import com.wipro.monolith.student.StudentResponse;
import com.wipro.monolith.student.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Marks module API.
 * DEPENDENCIES: Marks -> Student and Marks -> Course.
 * Every marks entry is checked against both modules before it is saved.
 */
@Service
public class MarksService {

    private final MarksRepository repository;
    private final StudentService studentService; // dependency on the Student module
    private final CourseService courseService;   // dependency on the Course module

    public MarksService(MarksRepository repository, StudentService studentService, CourseService courseService) {
        this.repository = repository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @Transactional
    public MarksResponse add(MarksRequest request) {
        StudentResponse student = studentService.getStudent(request.studentId()); // 404 if unknown
        CourseResponse course = courseService.getCourse(request.courseId());       // 404 if unknown
        if (repository.existsByStudentIdAndCourseId(student.studentId(), course.courseId())) {
            throw new DuplicateResourceException("Marks already recorded for student " + student.studentId()
                    + " in course " + course.courseId());
        }
        Marks saved = repository.save(new Marks(student.studentId(), course.courseId(), request.marks()));
        return buildResponse(saved, student, course);
    }

    public List<MarksResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<MarksResponse> getByStudent(Long studentId) {
        studentService.getStudent(studentId); // 404 if the student does not exist
        return repository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public MarksResponse updateMarks(Long marksId, MarksUpdateRequest request) {
        Marks marks = repository.findById(marksId)
                .orElseThrow(() -> new ResourceNotFoundException("Marks entry", marksId));
        marks.setMarks(request.marks());
        return toResponse(repository.save(marks));
    }

    public StudentReport getReport(Long studentId) {
        StudentResponse student = studentService.getStudent(studentId);
        List<MarksResponse> subjects = repository.findByStudentId(studentId).stream().map(this::toResponse).toList();
        double average = subjects.stream().mapToDouble(MarksResponse::marks).average().orElse(0);
        average = Math.round(average * 100.0) / 100.0;
        return new StudentReport(student.studentId(), student.studentName(), student.departmentName(),
                subjects, average, grade(average));
    }

    private MarksResponse toResponse(Marks marks) {
        return buildResponse(marks,
                studentService.getStudent(marks.getStudentId()),
                courseService.getCourse(marks.getCourseId()));
    }

    private MarksResponse buildResponse(Marks marks, StudentResponse student, CourseResponse course) {
        return new MarksResponse(marks.getMarksId(), student.studentId(), student.studentName(),
                course.courseId(), course.courseName(), marks.getMarks(), grade(marks.getMarks()));
    }

    private String grade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}
