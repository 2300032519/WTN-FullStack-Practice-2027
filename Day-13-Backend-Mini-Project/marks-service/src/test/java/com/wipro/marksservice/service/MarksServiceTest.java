package com.wipro.marksservice.service;

import com.wipro.marksservice.client.CourseClient;
import com.wipro.marksservice.client.StudentClient;
import com.wipro.marksservice.dto.CourseDto;
import com.wipro.marksservice.dto.MarksRequest;
import com.wipro.marksservice.dto.MarksResponse;
import com.wipro.marksservice.dto.StudentDto;
import com.wipro.marksservice.dto.StudentReport;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.exception.DuplicateResourceException;
import com.wipro.marksservice.exception.ResourceNotFoundException;
import com.wipro.marksservice.repository.MarksRepository;
import feign.FeignException;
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
import static org.mockito.Mockito.*;

/** Unit tests: the Student Service and Course Service are replaced by mocked Feign clients. */
@ExtendWith(MockitoExtension.class)
class MarksServiceTest {

    @Mock
    private MarksRepository repository;
    @Mock
    private StudentClient studentClient;
    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private MarksService service;

    private StudentDto anitha() {
        return new StudentDto(1L, "Anitha Reddy", "anitha@example.com", 1L, "CSE");
    }

    private CourseDto java() {
        return new CourseDto(1L, "Java Programming", 4, 1L, "CSE");
    }

    @Test
    @DisplayName("Add marks: student and course exist, marks are saved with the right grade")
    void add_success() {
        when(studentClient.getStudent(1L)).thenReturn(anitha());
        when(courseClient.getCourse(1L)).thenReturn(java());
        when(repository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);
        when(repository.save(any(Marks.class))).thenAnswer(invocation -> {
            Marks m = invocation.getArgument(0);
            m.setMarksId(100L);
            return m;
        });

        MarksResponse response = service.add(new MarksRequest(1L, 1L, 88));

        assertEquals(100L, response.marksId());
        assertEquals(88, response.marks());
        assertEquals("A", response.grade());
    }

    @Test
    @DisplayName("Add marks: duplicate (student, course) throws DuplicateResourceException")
    void add_duplicate() {
        when(studentClient.getStudent(1L)).thenReturn(anitha());
        when(courseClient.getCourse(1L)).thenReturn(java());
        when(repository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.add(new MarksRequest(1L, 1L, 50)));

        verify(repository, never()).save(any(Marks.class));
    }

    @Test
    @DisplayName("Add marks: Student Service answers 404, so ResourceNotFoundException and nothing else is called")
    void add_unknownStudent() {
        when(studentClient.getStudent(99L)).thenThrow(mock(FeignException.NotFound.class));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> service.add(new MarksRequest(99L, 1L, 60)));

        assertEquals("Student not found with id: 99", ex.getMessage());
        verifyNoInteractions(courseClient, repository);
    }

    @Test
    @DisplayName("Add marks: Course Service answers 404, so nothing is saved")
    void add_unknownCourse() {
        when(studentClient.getStudent(1L)).thenReturn(anitha());
        when(courseClient.getCourse(99L)).thenThrow(mock(FeignException.NotFound.class));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> service.add(new MarksRequest(1L, 99L, 60)));

        assertEquals("Course not found with id: 99", ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Report: average, overall grade and course names are combined from three sources")
    void getReport_calculatesAverageAndGrade() {
        when(studentClient.getStudent(1L)).thenReturn(anitha());
        when(repository.findByStudentId(1L)).thenReturn(List.of(new Marks(1L, 1L, 80), new Marks(1L, 2L, 90)));
        when(courseClient.getCourse(1L)).thenReturn(java());
        when(courseClient.getCourse(2L)).thenReturn(new CourseDto(2L, "DBMS", 3, 1L, "CSE"));

        StudentReport report = service.getReport(1L);

        assertEquals("Anitha Reddy", report.studentName());
        assertEquals("CSE", report.departmentName());
        assertEquals(2, report.subjects().size());
        assertEquals("DBMS", report.subjects().get(1).courseName());
        assertEquals(85.0, report.average());
        assertEquals("A", report.overallGrade());
    }

    @Test
    @DisplayName("Report: a student without marks gets an empty report with average 0")
    void getReport_noMarks() {
        when(studentClient.getStudent(1L)).thenReturn(anitha());
        when(repository.findByStudentId(1L)).thenReturn(List.of());

        StudentReport report = service.getReport(1L);

        assertTrue(report.subjects().isEmpty());
        assertEquals(0.0, report.average());
        verifyNoInteractions(courseClient);
    }

    @Test
    @DisplayName("Update marks: unknown marks id throws ResourceNotFoundException")
    void updateMarks_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateMarks(99L, new com.wipro.marksservice.dto.MarksUpdateRequest(70)));
    }
}
