package com.wipro.student.service;

import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository,
                          DepartmentRepository departmentRepository,
                          CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // Many-to-One: put a student into a department
    @Transactional
    public Optional<Student> assignDepartment(Long studentId, Long departmentId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Department> department = departmentRepository.findById(departmentId);
        if (student.isEmpty() || department.isEmpty()) {
            return Optional.empty();
        }
        student.get().setDepartment(department.get());
        return Optional.of(studentRepository.save(student.get()));
    }

    // Many-to-Many: enroll a student in a course (adds a row to student_course)
    @Transactional
    public Optional<Student> enrollCourse(Long studentId, Long courseId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Course> course = courseRepository.findById(courseId);
        if (student.isEmpty() || course.isEmpty()) {
            return Optional.empty();
        }
        student.get().getCourses().add(course.get());
        return Optional.of(studentRepository.save(student.get()));
    }
}
