package com.wipro.marksservice.controller;

import com.wipro.marksservice.entity.RegisteredStudent;
import com.wipro.marksservice.service.RegisteredStudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/marks/registered-students")
@Tag(name = "Kafka events")
public class RegisteredStudentController {

    private final RegisteredStudentService service;

    public RegisteredStudentController(RegisteredStudentService service) {
        this.service = service;
    }

    @Operation(summary = "Students whose registration event was received from Kafka")
    @GetMapping
    public List<RegisteredStudent> getAll() {
        return service.getAll();
    }
}
