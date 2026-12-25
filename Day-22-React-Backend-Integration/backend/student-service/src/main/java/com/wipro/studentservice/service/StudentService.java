package com.wipro.studentservice.service;

import com.wipro.studentservice.dto.StudentRequest;
import com.wipro.studentservice.dto.StudentCoursesResponse;
import com.wipro.studentservice.event.StudentRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import java.time.Instant;
import com.wipro.studentservice.dto.StudentResponse;
import com.wipro.studentservice.entity.Department;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.exception.DuplicateResourceException;
import com.wipro.studentservice.exception.ResourceNotFoundException;
import com.wipro.studentservice.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final DepartmentService departmentService; // same service, same database: a normal Java call
    private final CourseGateway courseGateway;         // remote call to the Course Service, protected by a circuit breaker
    private final ApplicationEventPublisher eventPublisher; // hands events to StudentEventPublisher (Kafka)

    public StudentService(StudentRepository repository, DepartmentService departmentService,
                          CourseGateway courseGateway, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.departmentService = departmentService;
        this.courseGateway = courseGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Department department = departmentService.getById(request.departmentId());
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student already exists with email: " + request.email());
        }
        Student saved = repository.save(new Student(request.studentName(), request.email(), department.getDepartmentId()));
        // Sent to Kafka after this transaction commits (see StudentEventPublisher)
        eventPublisher.publishEvent(new StudentRegisteredEvent(StudentRegisteredEvent.TYPE, saved.getStudentId(),
                saved.getStudentName(), saved.getEmail(), department.getDepartmentId(), department.getName(),
                Instant.now().toString()));
        return buildResponse(saved, department);
    }

    public List<StudentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse getStudent(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findEntity(id);
        Department department = departmentService.getById(request.departmentId());
        repository.findByEmail(request.email())
                .filter(other -> !other.getStudentId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Student already exists with email: " + request.email());
                });
        student.setStudentName(request.studentName());
        student.setEmail(request.email());
        student.setDepartmentId(department.getDepartmentId());
        return buildResponse(repository.save(student), department);
    }

    /** Student (local database) + courses of the student's department (remote call with circuit breaker). */
    public StudentCoursesResponse getStudentCourses(Long id) {
        StudentResponse student = getStudent(id); // 404 if the student does not exist; not part of the circuit breaker
        CourseGateway.CoursesResult result = courseGateway.getCoursesByDepartment(student.departmentId());
        return new StudentCoursesResponse(student.studentId(), student.studentName(), student.departmentName(),
                result.courses(), result.available(), result.message());
    }

    /** Day 22: students whose name or email contains the text. An empty text returns everybody. */
    public List<StudentResponse> search(String text) {
        String q = text == null ? "" : text.trim();
        if (q.isEmpty()) {
            return getAll();
        }
        return repository.findByStudentNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Day 22: delete a student. The Marks Service is told through Kafka (STUDENT_DELETED) so that it can remove
     * the marks of this student: the marks live in another database, so this service cannot delete them itself.
     */
    @Transactional
    public void delete(Long id) {
        Student student = findEntity(id);
        Department department = departmentService.getById(student.getDepartmentId());
        repository.delete(student);
        eventPublisher.publishEvent(new StudentRegisteredEvent(StudentRegisteredEvent.DELETED, student.getStudentId(),
                student.getStudentName(), student.getEmail(), department.getDepartmentId(), department.getName(),
                Instant.now().toString()));
    }

    private Student findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    private StudentResponse toResponse(Student student) {
        return buildResponse(student, departmentService.getById(student.getDepartmentId()));
    }

    private StudentResponse buildResponse(Student student, Department department) {
        return new StudentResponse(student.getStudentId(), student.getStudentName(), student.getEmail(),
                department.getDepartmentId(), department.getName());
    }
}
