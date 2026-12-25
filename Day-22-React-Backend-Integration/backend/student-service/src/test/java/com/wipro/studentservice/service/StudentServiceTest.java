package com.wipro.studentservice.service;

import com.wipro.studentservice.dto.CourseDto;
import com.wipro.studentservice.dto.StudentCoursesResponse;
import com.wipro.studentservice.dto.StudentRequest;
import com.wipro.studentservice.dto.StudentResponse;
import com.wipro.studentservice.entity.Department;
import com.wipro.studentservice.entity.Student;
import com.wipro.studentservice.event.StudentRegisteredEvent;
import com.wipro.studentservice.exception.DuplicateResourceException;
import com.wipro.studentservice.exception.ResourceNotFoundException;
import com.wipro.studentservice.repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit tests: no Spring, no database, no Kafka. Every dependency is a Mockito mock. */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private CourseGateway courseGateway;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private StudentService service;

    private Department cse() {
        Department d = new Department("CSE");
        d.setDepartmentId(1L);
        return d;
    }

    private Student student(Long id) {
        Student s = new Student("Anitha Reddy", "anitha@example.com", 1L);
        s.setStudentId(id);
        return s;
    }

    @Test
    @DisplayName("Register student: saves it and publishes a StudentRegisteredEvent")
    void create_savesAndPublishesEvent() {
        when(departmentService.getById(1L)).thenReturn(cse());
        when(repository.existsByEmail("himasri@example.com")).thenReturn(false);
        when(repository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setStudentId(10L);
            return s;
        });

        StudentResponse response = service.create(new StudentRequest("Himasri", "himasri@example.com", 1L));

        assertEquals(10L, response.studentId());
        assertEquals("CSE", response.departmentName());

        ArgumentCaptor<StudentRegisteredEvent> captor = ArgumentCaptor.forClass(StudentRegisteredEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        StudentRegisteredEvent event = captor.getValue();
        assertEquals(StudentRegisteredEvent.TYPE, event.eventType());
        assertEquals(10L, event.studentId());
        assertEquals("Himasri", event.studentName());
        assertEquals("CSE", event.departmentName());
    }

    @Test
    @DisplayName("Register student: duplicate email throws and publishes nothing")
    void create_duplicateEmail() {
        when(departmentService.getById(1L)).thenReturn(cse());
        when(repository.existsByEmail("anitha@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new StudentRequest("Copy", "anitha@example.com", 1L)));

        verify(repository, never()).save(any(Student.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("Register student: unknown department throws and nothing is saved or published")
    void create_unknownDepartment() {
        when(departmentService.getById(99L)).thenThrow(new ResourceNotFoundException("Department", 99L));

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(new StudentRequest("Ghost", "ghost@example.com", 99L)));

        verifyNoInteractions(repository, eventPublisher);
    }

    @Test
    @DisplayName("Get student: unknown id throws ResourceNotFoundException")
    void getStudent_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.getStudent(99L));

        assertEquals("Student not found with id: 99", ex.getMessage());
    }

    @Test
    @DisplayName("Student courses: Course Service up, courses are returned")
    void getStudentCourses_courseServiceUp() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L)));
        when(departmentService.getById(1L)).thenReturn(cse());
        when(courseGateway.getCoursesByDepartment(1L)).thenReturn(new CourseGateway.CoursesResult(
                List.of(new CourseDto(1L, "Java Programming", 4, 1L, "CSE")), true, "OK"));

        StudentCoursesResponse response = service.getStudentCourses(5L);

        assertTrue(response.courseServiceAvailable());
        assertEquals(1, response.courses().size());
        assertEquals("Java Programming", response.courses().get(0).courseName());
    }

    @Test
    @DisplayName("Student courses: Course Service down, fallback data keeps the student details")
    void getStudentCourses_courseServiceDown() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L)));
        when(departmentService.getById(1L)).thenReturn(cse());
        when(courseGateway.getCoursesByDepartment(1L)).thenReturn(new CourseGateway.CoursesResult(
                List.of(), false, "Course Service is currently unavailable. Showing student details only."));

        StudentCoursesResponse response = service.getStudentCourses(5L);

        assertFalse(response.courseServiceAvailable());
        assertTrue(response.courses().isEmpty());
        assertEquals("Anitha Reddy", response.studentName());
        assertTrue(response.message().contains("unavailable"));
    }

    @Test
    @DisplayName("Delete student: removes it and publishes a STUDENT_DELETED event")
    void delete_removesStudentAndPublishesEvent() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L)));
        when(departmentService.getById(1L)).thenReturn(cse());

        service.delete(5L);

        verify(repository).delete(any(Student.class));
        ArgumentCaptor<StudentRegisteredEvent> captor = ArgumentCaptor.forClass(StudentRegisteredEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertEquals(StudentRegisteredEvent.DELETED, captor.getValue().eventType());
        assertEquals(5L, captor.getValue().studentId());
    }

    @Test
    @DisplayName("Delete student: unknown id throws and nothing is deleted or published")
    void delete_unknownStudent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));

        verify(repository, never()).delete(any(Student.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("Search: the text is trimmed and the repository is asked for name or email")
    void search_findsByNameOrEmail() {
        when(repository.findByStudentNameContainingIgnoreCaseOrEmailContainingIgnoreCase("ani", "ani"))
                .thenReturn(List.of(student(1L)));
        when(departmentService.getById(1L)).thenReturn(cse());

        List<StudentResponse> result = service.search("  ani ");

        assertEquals(1, result.size());
        assertEquals("Anitha Reddy", result.get(0).studentName());
    }

    @Test
    @DisplayName("Search: an empty text returns every student")
    void search_blankReturnsAll() {
        when(repository.findAll()).thenReturn(List.of(student(1L), student(2L)));
        when(departmentService.getById(1L)).thenReturn(cse());

        assertEquals(2, service.search("   ").size());
    }
}
