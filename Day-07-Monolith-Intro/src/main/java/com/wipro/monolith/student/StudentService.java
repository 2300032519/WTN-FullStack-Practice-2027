package com.wipro.monolith.student;

import com.wipro.monolith.common.DuplicateResourceException;
import com.wipro.monolith.common.ResourceNotFoundException;
import com.wipro.monolith.department.Department;
import com.wipro.monolith.department.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Student module API.
 * DEPENDENCY: Student -> Department (checks the department exists and reads its name).
 * The Marks module calls getStudent().
 */
@Service
public class StudentService {

    private final StudentRepository repository;
    private final DepartmentService departmentService; // dependency on another module

    public StudentService(StudentRepository repository, DepartmentService departmentService) {
        this.repository = repository;
        this.departmentService = departmentService;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Department department = departmentService.getById(request.departmentId()); // 404 if unknown
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student already exists with email: " + request.email());
        }
        Student saved = repository.save(new Student(request.studentName(), request.email(), department.getDepartmentId()));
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
