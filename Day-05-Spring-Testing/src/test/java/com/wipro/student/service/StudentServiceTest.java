package com.wipro.student.service;

import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.repository.CourseRepository;
import com.wipro.student.repository.DepartmentRepository;
import com.wipro.student.repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Pure unit tests: no Spring context, no database.
 * The repositories are Mockito mocks, so only StudentService logic is tested.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private CourseRepository courseRepository;

    // Mockito creates a real StudentService and injects the three mocks above into its constructor
    @InjectMocks
    private StudentService studentService;

    private Student sample(Long id, String name, String email, double marks) {
        Student s = new Student(name, email, marks);
        s.setStudentId(id);
        return s;
    }

    // ---------------- 1. Student creation ----------------

    @Test
    @DisplayName("Create student: saves and returns the student")
    void createStudent_success() {
        Student input = new Student("Himasri", "himasri@example.com", 95.5);

        when(studentRepository.existsByEmail("himasri@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setStudentId(1L); // pretend the database generated the id
            return s;
        });

        Student result = studentService.createStudent(input, null);

        assertNotNull(result.getStudentId());
        assertEquals("Himasri", result.getStudentName());
        assertEquals(95.5, result.getMarks());
        verify(studentRepository).existsByEmail("himasri@example.com");
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    @DisplayName("Create student: duplicate email throws DuplicateStudentException")
    void createStudent_duplicateEmail() {
        Student input = new Student("Copy Cat", "himasri@example.com", 60);
        when(studentRepository.existsByEmail("himasri@example.com")).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> studentService.createStudent(input, null));

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Create student: marks above 100 throws InvalidMarksException")
    void createStudent_invalidMarks() {
        Student input = new Student("Too High", "high@example.com", 150);

        assertThrows(InvalidMarksException.class, () -> studentService.createStudent(input, null));

        verifyNoInteractions(studentRepository); // the rule fails before any database call
    }

    // ---------------- 2. Student retrieval ----------------

    @Test
    @DisplayName("Get student by id: returns the student when found")
    void getStudentById_found() {
        Student student = sample(1L, "Himasri", "himasri@example.com", 95.5);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals(1L, result.getStudentId());
        assertEquals("Himasri", result.getStudentName());
        verify(studentRepository).findById(1L);
    }

    @Test
    @DisplayName("Get all students: returns every student")
    void getAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(
                sample(1L, "Himasri", "himasri@example.com", 95.5),
                sample(2L, "Ravi", "ravi@example.com", 72)));

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        verify(studentRepository).findAll();
    }

    // ---------------- 3. Student not found ----------------

    @Test
    @DisplayName("Get student by id: throws StudentNotFoundException when missing")
    void getStudentById_notFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentNotFoundException ex =
                assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));

        assertEquals("Student not found with id: 99", ex.getMessage());
    }

    // ---------------- 4. Student deletion ----------------

    @Test
    @DisplayName("Delete student: deletes by id when the student exists")
    void deleteStudent_success() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Delete student: throws StudentNotFoundException and deletes nothing when missing")
    void deleteStudent_notFound() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99L));

        verify(studentRepository, never()).deleteById(anyLong());
    }

    // ---------------- Extra: update rules ----------------

    @Test
    @DisplayName("Update marks: valid marks are saved")
    void updateMarks_valid() {
        Student student = sample(1L, "Himasri", "himasri@example.com", 80);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.updateMarks(1L, 92.5);

        assertEquals(92.5, result.getMarks());
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("Update student: email used by a different student throws DuplicateStudentException")
    void updateStudent_emailBelongsToAnotherStudent() {
        Student existing = sample(1L, "Himasri", "himasri@example.com", 90);
        Student other = sample(2L, "Ravi", "ravi@example.com", 70);
        Student updated = new Student("Himasri", "ravi@example.com", 90);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateStudentException.class, () -> studentService.updateStudent(1L, updated));

        verify(studentRepository, never()).save(any(Student.class));
    }
}
