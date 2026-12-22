package com.wipro.courseservice.service;

import feign.FeignException;
import com.wipro.courseservice.client.DepartmentClient;
import com.wipro.courseservice.dto.CourseRequest;
import com.wipro.courseservice.dto.CourseResponse;
import com.wipro.courseservice.dto.DepartmentDto;
import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.exception.ResourceNotFoundException;
import com.wipro.courseservice.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Day 9: department data now comes from the Student Service through OpenFeign (Eureka + LoadBalancer).
 * DEPENDENCY: Course Service -> Student Service.
 */
@Service
public class CourseService {

    private final CourseRepository repository;
    private final DepartmentClient departmentClient;

    public CourseService(CourseRepository repository, DepartmentClient departmentClient) {
        this.repository = repository;
        this.departmentClient = departmentClient;
    }

    public CourseResponse create(CourseRequest request) {
        DepartmentDto department = fetchDepartment(request.departmentId()); // 404 if the department does not exist
        Course saved = repository.save(new Course(request.courseName(), request.credits(), department.departmentId()));
        return buildResponse(saved, department.name());
    }

    public List<CourseResponse> getAll() {
        return toResponses(repository.findAll());
    }

    public List<CourseResponse> getByDepartment(Long departmentId) {
        fetchDepartment(departmentId);
        return toResponses(repository.findByDepartmentId(departmentId));
    }

    public CourseResponse getCourse(Long id) {
        Course course = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course", id));
        return buildResponse(course, fetchDepartment(course.getDepartmentId()).name());
    }

    // One remote call per distinct department, not one per course
    private List<CourseResponse> toResponses(List<Course> courses) {
        Map<Long, String> names = new HashMap<>();
        return courses.stream()
                .map(c -> buildResponse(c, names.computeIfAbsent(c.getDepartmentId(), id -> fetchDepartment(id).name())))
                .toList();
    }

    private DepartmentDto fetchDepartment(Long id) {
        try {
            return departmentClient.getDepartment(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Department", id);
        }
    }

    private CourseResponse buildResponse(Course c, String departmentName) {
        return new CourseResponse(c.getCourseId(), c.getCourseName(), c.getCredits(), c.getDepartmentId(), departmentName);
    }
}
