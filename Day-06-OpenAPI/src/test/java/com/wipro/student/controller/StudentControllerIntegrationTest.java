package com.wipro.student.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.student.entity.Student;
import com.wipro.student.exception.DuplicateStudentException;
import com.wipro.student.exception.InvalidMarksException;
import com.wipro.student.exception.StudentNotFoundException;
import com.wipro.student.repository.StudentRepository;
import com.wipro.student.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test of the web layer. @WebMvcTest starts Spring MVC (controllers, JSON conversion,
 * @Valid validation and GlobalExceptionHandler) but not the database. MockMvc sends real-looking
 * HTTP requests without starting a server. The service and repository are replaced by mocks.
 */
@WebMvcTest(StudentController.class)
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private StudentRepository studentRepository; // the controller also injects it for pagination/JPQL endpoints

    private Student sample(Long id, String name, String email, double marks) {
        Student s = new Student(name, email, marks);
        s.setStudentId(id);
        return s;
    }

    // ---------------- GET ----------------

    @Test
    @DisplayName("GET /students returns 200 and the list")
    void getAllStudents() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(
                sample(1L, "Himasri", "himasri@example.com", 95.5),
                sample(2L, "Ravi", "ravi@example.com", 72)));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].studentName").value("Himasri"));
    }

    @Test
    @DisplayName("GET /students/1 returns 200 and the student")
    void getStudentById() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(sample(1L, "Himasri", "himasri@example.com", 95.5));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("himasri@example.com"));
    }

    @Test
    @DisplayName("GET /students/99 returns 404 with the error JSON")
    void getStudentById_notFound() throws Exception {
        when(studentService.getStudentById(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/students/99"));
    }

    @Test
    @DisplayName("GET /students/abc returns 400 (wrong parameter type)")
    void getStudentById_wrongType() throws Exception {
        mockMvc.perform(get("/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for parameter 'id'"));
    }

    // ---------------- POST ----------------

    @Test
    @DisplayName("POST /students with valid data returns 201")
    void createStudent_success() throws Exception {
        Student request = new Student("Himasri", "himasri@example.com", 95.5);
        when(studentService.createStudent(any(Student.class), isNull()))
                .thenReturn(sample(1L, "Himasri", "himasri@example.com", 95.5));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Himasri"));
    }

    @Test
    @DisplayName("POST /students with invalid data returns 400 with fieldErrors and never calls the service")
    void createStudent_validationFails() throws Exception {
        String invalidJson = """
                {"studentName": "", "email": "not-an-email", "marks": 150}
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.studentName").value("Student name cannot be empty"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be a valid email address"))
                .andExpect(jsonPath("$.fieldErrors.marks").value("Marks must not be more than 100"));

        verifyNoInteractions(studentService);
    }

    @Test
    @DisplayName("POST /students with an existing email returns 409")
    void createStudent_duplicate() throws Exception {
        Student request = new Student("Copy Cat", "himasri@example.com", 60);
        when(studentService.createStudent(any(Student.class), isNull()))
                .thenThrow(new DuplicateStudentException("himasri@example.com"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Student already exists with email: himasri@example.com"));
    }

    @Test
    @DisplayName("POST /students with malformed JSON returns 400")
    void createStudent_malformedJson() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"studentName\": \"Broken\", "))
                .andExpect(status().isBadRequest());
    }

    // ---------------- PUT / PATCH ----------------

    @Test
    @DisplayName("PUT /students/1 updates and returns 200")
    void updateStudent() throws Exception {
        Student request = new Student("Himasri", "himasri@example.com", 98);
        when(studentService.updateStudent(eq(1L), any(Student.class)))
                .thenReturn(sample(1L, "Himasri", "himasri@example.com", 98));

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(98.0));
    }

    @Test
    @DisplayName("PATCH /students/1/marks?marks=150 returns 400 (InvalidMarksException)")
    void updateMarks_invalid() throws Exception {
        when(studentService.updateMarks(1L, 150.0)).thenThrow(new InvalidMarksException(150));

        mockMvc.perform(patch("/students/1/marks").param("marks", "150"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid marks: 150.0. Marks must be between 0 and 100"));
    }

    // ---------------- DELETE ----------------

    @Test
    @DisplayName("DELETE /students/1 returns 204 and calls the service")
    void deleteStudent() throws Exception {
        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    @DisplayName("DELETE /students/99 returns 404")
    void deleteStudent_notFound() throws Exception {
        doThrow(new StudentNotFoundException(99L)).when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }
}
