package com.wipro.monolith.config;

import com.wipro.monolith.course.CourseRequest;
import com.wipro.monolith.course.CourseResponse;
import com.wipro.monolith.course.CourseService;
import com.wipro.monolith.department.Department;
import com.wipro.monolith.department.DepartmentRepository;
import com.wipro.monolith.department.DepartmentRequest;
import com.wipro.monolith.department.DepartmentService;
import com.wipro.monolith.marks.MarksRequest;
import com.wipro.monolith.marks.MarksService;
import com.wipro.monolith.student.StudentRequest;
import com.wipro.monolith.student.StudentResponse;
import com.wipro.monolith.student.StudentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Loads sample data through the module services (so the cross-module checks run too). Only when empty. */
@Component
public class DataLoader implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final DepartmentService departmentService;
    private final StudentService studentService;
    private final CourseService courseService;
    private final MarksService marksService;

    public DataLoader(DepartmentRepository departmentRepository, DepartmentService departmentService,
                      StudentService studentService, CourseService courseService, MarksService marksService) {
        this.departmentRepository = departmentRepository;
        this.departmentService = departmentService;
        this.studentService = studentService;
        this.courseService = courseService;
        this.marksService = marksService;
    }

    @Override
    public void run(String... args) {
        if (departmentRepository.count() > 0) {
            return;
        }

        Department cse = departmentService.create(new DepartmentRequest("CSE"));
        Department ece = departmentService.create(new DepartmentRequest("ECE"));
        Department it = departmentService.create(new DepartmentRequest("IT"));

        StudentResponse anitha = studentService.create(new StudentRequest("Anitha Reddy", "anitha@example.com", cse.getDepartmentId()));
        StudentResponse ravi = studentService.create(new StudentRequest("Ravi Kumar", "ravi@example.com", ece.getDepartmentId()));
        StudentResponse suresh = studentService.create(new StudentRequest("Suresh Babu", "suresh@example.com", it.getDepartmentId()));
        StudentResponse priya = studentService.create(new StudentRequest("Priya Sharma", "priya@example.com", cse.getDepartmentId()));
        StudentResponse kiran = studentService.create(new StudentRequest("Kiran Teja", "kiran@example.com", ece.getDepartmentId()));
        StudentResponse divya = studentService.create(new StudentRequest("Divya Sree", "divya@example.com", cse.getDepartmentId()));

        CourseResponse java = courseService.create(new CourseRequest("Java Programming", 4, cse.getDepartmentId()));
        CourseResponse dbms = courseService.create(new CourseRequest("DBMS", 3, cse.getDepartmentId()));
        CourseResponse digital = courseService.create(new CourseRequest("Digital Electronics", 3, ece.getDepartmentId()));
        CourseResponse web = courseService.create(new CourseRequest("Web Technologies", 3, it.getDepartmentId()));
        CourseResponse ds = courseService.create(new CourseRequest("Data Structures", 4, cse.getDepartmentId()));

        mark(anitha, java, 88);   mark(anitha, dbms, 92);  mark(anitha, ds, 79);
        mark(ravi, digital, 72);
        mark(suresh, web, 65);
        mark(priya, java, 91);    mark(priya, dbms, 85);
        mark(kiran, digital, 78);
        mark(divya, java, 95);    mark(divya, ds, 90);
    }

    private void mark(StudentResponse student, CourseResponse course, double marks) {
        marksService.add(new MarksRequest(student.studentId(), course.courseId(), marks));
    }
}
