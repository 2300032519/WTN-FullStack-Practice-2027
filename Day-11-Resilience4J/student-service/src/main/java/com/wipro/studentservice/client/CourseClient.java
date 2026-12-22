package com.wipro.studentservice.client;

import com.wipro.studentservice.dto.CourseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/courses/department/{departmentId}")
    List<CourseDto> getCoursesByDepartment(@PathVariable("departmentId") Long departmentId);
}
