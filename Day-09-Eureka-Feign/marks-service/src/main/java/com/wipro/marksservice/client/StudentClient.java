package com.wipro.marksservice.client;

import com.wipro.marksservice.dto.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** "student-service" is the name registered in Eureka; LoadBalancer picks an instance. */
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    StudentDto getStudent(@PathVariable("id") Long id);
}
