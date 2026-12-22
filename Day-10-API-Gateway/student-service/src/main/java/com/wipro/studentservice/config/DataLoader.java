package com.wipro.studentservice.config;

import com.wipro.studentservice.entity.Department;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.repository.DepartmentRepository;
import com.wipro.studentservice.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Sample data, loaded only when the database is empty. */
@Component
public class DataLoader implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public DataLoader(DepartmentRepository departmentRepository, StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        if (departmentRepository.count() > 0) {
            return;
        }
        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Department it = departmentRepository.save(new Department("IT"));

        studentRepository.save(new Student("Anitha Reddy", "anitha@example.com", cse.getDepartmentId()));
        studentRepository.save(new Student("Ravi Kumar", "ravi@example.com", ece.getDepartmentId()));
        studentRepository.save(new Student("Suresh Babu", "suresh@example.com", it.getDepartmentId()));
        studentRepository.save(new Student("Priya Sharma", "priya@example.com", cse.getDepartmentId()));
        studentRepository.save(new Student("Kiran Teja", "kiran@example.com", ece.getDepartmentId()));
        studentRepository.save(new Student("Divya Sree", "divya@example.com", cse.getDepartmentId()));
    }
}
