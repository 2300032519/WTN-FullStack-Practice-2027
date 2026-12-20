package com.wipro.student.config;

import com.wipro.student.entity.Address;
import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Inserts sample data on startup so pagination, sorting and relationships can be
 * demonstrated straight away. It does nothing if students already exist.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public DataLoader(StudentRepository studentRepository,
                      DepartmentRepository departmentRepository,
                      CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }

        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Department it = departmentRepository.save(new Department("IT"));

        Course java = courseRepository.save(new Course("Java Programming", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));
        Course react = courseRepository.save(new Course("React", 3));
        Course python = courseRepository.save(new Course("Python", 3));

        create("Anitha Reddy", "anitha@example.com", 88.0, "Vijayawada", cse, java, dbms);
        create("Ravi Kumar", "ravi@example.com", 72.5, "Guntur", ece, python);
        create("Suresh Babu", "suresh@example.com", 65.0, "Hyderabad", it, dbms, react);
        create("Priya Sharma", "priya@example.com", 91.5, "Vijayawada", cse, java, react);
        create("Kiran Teja", "kiran@example.com", 78.0, "Vizag", ece, java);
        create("Meena Kumari", "meena@example.com", 84.25, "Tirupati", it, python, dbms);
        create("Arjun Varma", "arjun@example.com", 59.5, "Guntur", cse, python);
        create("Divya Sree", "divya@example.com", 95.0, "Vijayawada", cse, java, dbms, react);
    }

    private void create(String name, String email, double marks, String city,
                        Department department, Course... courses) {
        Student s = new Student(name, email, marks);
        s.setAddress(new Address("Main Road", city, "Andhra Pradesh", "5200" + (10 + name.length())));
        s.setDepartment(department);
        for (Course c : courses) {
            s.getCourses().add(c);
        }
        studentRepository.save(s);
    }
}
