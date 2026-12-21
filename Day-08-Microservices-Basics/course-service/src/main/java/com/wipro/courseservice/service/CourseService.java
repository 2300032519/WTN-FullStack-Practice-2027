package com.wipro.courseservice.service;

import com.wipro.courseservice.dto.CourseRequest;
import com.wipro.courseservice.dto.CourseResponse;
import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.exception.ResourceNotFoundException;
import com.wipro.courseservice.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Day 8: this service works completely on its own. It does not call any other service. */
@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public CourseResponse create(CourseRequest request) {
        Course saved = repository.save(new Course(request.courseName(), request.credits(), request.departmentId()));
        return toResponse(saved);
    }

    public List<CourseResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<CourseResponse> getByDepartment(Long departmentId) {
        return repository.findByDepartmentId(departmentId).stream().map(this::toResponse).toList();
    }

    public CourseResponse getCourse(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course", id)));
    }

    private CourseResponse toResponse(Course c) {
        return new CourseResponse(c.getCourseId(), c.getCourseName(), c.getCredits(), c.getDepartmentId());
    }
}
