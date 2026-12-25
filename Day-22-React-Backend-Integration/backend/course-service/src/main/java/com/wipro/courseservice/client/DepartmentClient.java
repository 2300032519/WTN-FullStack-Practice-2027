package com.wipro.courseservice.client;

import com.wipro.courseservice.dto.DepartmentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client: declares the HTTP call, Spring creates the implementation.
 * name = "student-service" is the name registered in Eureka. There is NO host or port here:
 * Spring Cloud LoadBalancer asks Eureka for the instances and picks one.
 */
@FeignClient(name = "student-service")
public interface DepartmentClient {

    @GetMapping("/departments/{id}")
    DepartmentDto getDepartment(@PathVariable("id") Long id);
}
