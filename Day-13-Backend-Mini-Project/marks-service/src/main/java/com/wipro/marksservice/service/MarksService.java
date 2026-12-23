package com.wipro.marksservice.service;

import feign.FeignException;
import com.wipro.marksservice.client.CourseClient;
import com.wipro.marksservice.client.StudentClient;
import com.wipro.marksservice.dto.CourseDto;
import com.wipro.marksservice.dto.MarksRequest;
import com.wipro.marksservice.dto.MarksResponse;
import com.wipro.marksservice.dto.MarksUpdateRequest;
import com.wipro.marksservice.dto.StudentDto;
import com.wipro.marksservice.dto.StudentReport;
import com.wipro.marksservice.dto.SubjectMarks;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.exception.DuplicateResourceException;
import com.wipro.marksservice.exception.ResourceNotFoundException;
import com.wipro.marksservice.repository.MarksRepository;
import com.wipro.marksservice.util.GradeCalculator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Day 9: the Marks Service now talks to the Student Service and the Course Service through OpenFeign.
 * DEPENDENCIES: Marks Service -> Student Service, Marks Service -> Course Service.
 */
@Service
public class MarksService {

    private final MarksRepository repository;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    public MarksService(MarksRepository repository, StudentClient studentClient, CourseClient courseClient) {
        this.repository = repository;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
    }

    public MarksResponse add(MarksRequest request) {
        StudentDto student = fetchStudent(request.studentId()); // remote call, 404 if unknown
        CourseDto course = fetchCourse(request.courseId());     // remote call, 404 if unknown
        return save(student.studentId(), course.courseId(), request.marks());
    }

    // Not @Transactional: it is called from inside this class, and the repository calls are transactional already
    private MarksResponse save(Long studentId, Long courseId, double marks) {
        if (repository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateResourceException("Marks already recorded for student " + studentId
                    + " in course " + courseId);
        }
        try {
            return toResponse(repository.save(new Marks(studentId, courseId, marks)));
        } catch (DataIntegrityViolationException e) {
            // Two requests passed the check above at the same moment: the unique constraint
            // (student_id, course_id) stopped the second one. Report it as a duplicate (409), not a 500.
            throw new DuplicateResourceException("Marks already recorded for student " + studentId
                    + " in course " + courseId);
        }
    }

    public List<MarksResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<MarksResponse> getByStudent(Long studentId) {
        return repository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    public List<MarksResponse> getByCourse(Long courseId) {
        return repository.findByCourseId(courseId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public MarksResponse updateMarks(Long marksId, MarksUpdateRequest request) {
        Marks marks = repository.findById(marksId)
                .orElseThrow(() -> new ResourceNotFoundException("Marks entry", marksId));
        marks.setMarks(request.marks());
        return toResponse(repository.save(marks));
    }

    /** Combines data from three services: this one (marks), Student Service and Course Service. */
    public StudentReport getReport(Long studentId) {
        StudentDto student = fetchStudent(studentId);
        List<SubjectMarks> subjects = repository.findByStudentId(studentId).stream()
                .map(m -> {
                    CourseDto course = fetchCourse(m.getCourseId());
                    return new SubjectMarks(course.courseId(), course.courseName(), m.getMarks(), grade(m.getMarks()));
                })
                .toList();
        double average = subjects.stream().mapToDouble(SubjectMarks::marks).average().orElse(0);
        average = Math.round(average * 100.0) / 100.0;
        return new StudentReport(student.studentId(), student.studentName(), student.departmentName(),
                subjects, average, grade(average));
    }

    private StudentDto fetchStudent(Long id) {
        try {
            return studentClient.getStudent(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Student", id);
        }
    }

    private CourseDto fetchCourse(Long id) {
        try {
            return courseClient.getCourse(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Course", id);
        }
    }

    private MarksResponse toResponse(Marks m) {
        return new MarksResponse(m.getMarksId(), m.getStudentId(), m.getCourseId(), m.getMarks(), grade(m.getMarks()));
    }

    private String grade(double marks) {
        return GradeCalculator.grade(marks);
    }
}
