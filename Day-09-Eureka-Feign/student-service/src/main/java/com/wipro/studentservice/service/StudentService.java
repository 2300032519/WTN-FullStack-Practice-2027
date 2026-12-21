package com.wipro.studentservice.service;

import com.wipro.studentservice.dto.StudentRequest;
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

    public StudentService(StudentRepository repository, DepartmentService departmentService) {
        this.repository = repository;
        this.departmentService = departmentService;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Department department = departmentService.getById(request.departmentId());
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
