package com.wipro.student.service;

import com.wipro.student.entity.Course;
import com.wipro.student.entity.Department;
import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Transactional
    public Student createStudent(Student student, Long departmentId) {
        validateMarks(student.getMarks());
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateStudentException(student.getEmail());
        }
        student.setStudentId(null);
        if (departmentId != null) {
            student.setDepartment(findDepartment(departmentId));
        }
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student updated) {
        Student existing = getStudentById(id);
        validateMarks(updated.getMarks());
        // The email may only clash with a *different* student
        studentRepository.findByEmail(updated.getEmail())
                .filter(other -> !other.getStudentId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateStudentException(updated.getEmail());
                });
        existing.setStudentName(updated.getStudentName());
        existing.setEmail(updated.getEmail());
        existing.setMarks(updated.getMarks());
        if (updated.getAddress() != null) {
            existing.setAddress(updated.getAddress());
        }
        return studentRepository.save(existing);
    }

    @Transactional
    public Student updateMarks(Long id, double marks) {
        validateMarks(marks);
        Student student = getStudentById(id);
        student.setMarks(marks);
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }

    // Many-to-One: put a student into a department
    @Transactional
    public Student assignDepartment(Long studentId, Long departmentId) {
        Student student = getStudentById(studentId);
        student.setDepartment(findDepartment(departmentId));
        return studentRepository.save(student);
    }

    // Many-to-Many: enroll a student in a course
    @Transactional
    public Student enrollCourse(Long studentId, Long courseId) {
        Student student = getStudentById(studentId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Course not found with id: " + courseId));
        student.getCourses().add(course);
        return studentRepository.save(student);
    }

    // Business rule. @Valid already checks request bodies, but the service must protect
    // itself too, because it can be called from places that skip controller validation.
    private void validateMarks(double marks) {
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException(marks);
        }
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Department not found with id: " + departmentId));
    }
}
