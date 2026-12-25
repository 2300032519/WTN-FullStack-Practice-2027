package com.wipro.marksservice.service;

import com.wipro.marksservice.entity.RegisteredStudent;
import com.wipro.marksservice.event.StudentRegisteredEvent;
import com.wipro.marksservice.repository.MarksRepository;
import com.wipro.marksservice.repository.RegisteredStudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisteredStudentServiceTest {

    @Mock
    private RegisteredStudentRepository repository;
    @Mock
    private MarksRepository marksRepository;

    @InjectMocks
    private RegisteredStudentService service;

    private StudentRegisteredEvent event(String type) {
        return new StudentRegisteredEvent(type, 7L, "Kafka Student", "kafka@example.com", 1L, "CSE", "2026-12-24T10:00:00Z");
    }

    @Test
    @DisplayName("STUDENT_REGISTERED for a new student opens a marks sheet")
    void openMarksSheet_savesNewStudent() {
        when(repository.existsByStudentId(7L)).thenReturn(false);

        service.openMarksSheet(event("STUDENT_REGISTERED"));

        verify(repository).save(any(RegisteredStudent.class));
    }

    @Test
    @DisplayName("The same event twice is stored once (idempotent consumer)")
    void openMarksSheet_ignoresDuplicate() {
        when(repository.existsByStudentId(7L)).thenReturn(true);

        service.openMarksSheet(event("STUDENT_REGISTERED"));

        verify(repository, never()).save(any(RegisteredStudent.class));
    }

    @Test
    @DisplayName("STUDENT_DELETED removes the marks and the marks sheet of the student")
    void closeMarksSheet_deletesMarksAndSheet() {
        service.closeMarksSheet(event("STUDENT_DELETED"));

        verify(marksRepository).deleteByStudentId(7L);
        verify(repository).deleteByStudentId(7L);
    }
}
