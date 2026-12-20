package com.wipro.monolith.course;

import com.wipro.monolith.common.ResourceNotFoundException;
import com.wipro.monolith.department.Department;
import com.wipro.monolith.department.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Course module API.
 * DEPENDENCY: Course -> Department (checks the department exists and reads its name).
 * The Marks module calls getCourse().
 */
@Service
public class CourseService {

    private final CourseRepository repository;
    private final DepartmentService departmentService; // dependency on another module

    public CourseService(CourseRepository repository, DepartmentService departmentService) {
        this.repository = repository;
        this.departmentService = departmentService;
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Department department = departmentService.getById(request.departmentId());
        Course saved = repository.save(new Course(request.courseName(), request.credits(), department.getDepartmentId()));
        return buildResponse(saved, department);
    }

    public List<CourseResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<CourseResponse> getByDepartment(Long departmentId) {
        departmentService.getById(departmentId); // 404 if the department does not exist
        return repository.findByDepartmentId(departmentId).stream().map(this::toResponse).toList();
    }

    public CourseResponse getCourse(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course", id)));
    }

    private CourseResponse toResponse(Course course) {
        return buildResponse(course, departmentService.getById(course.getDepartmentId()));
    }

    private CourseResponse buildResponse(Course course, Department department) {
        return new CourseResponse(course.getCourseId(), course.getCourseName(), course.getCredits(),
                department.getDepartmentId(), department.getName());
    }
}
