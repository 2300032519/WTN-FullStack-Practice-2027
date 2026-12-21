package com.wipro.marksservice.service;

import com.wipro.marksservice.dto.MarksRequest;
import com.wipro.marksservice.dto.MarksResponse;
import com.wipro.marksservice.dto.MarksUpdateRequest;
import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.exception.DuplicateResourceException;
import com.wipro.marksservice.exception.ResourceNotFoundException;
import com.wipro.marksservice.repository.MarksRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Day 8: this service works completely on its own. It does NOT check that the student or the
 * course exists, because that data lives in other services. Day 9 fixes this with OpenFeign.
 */
@Service
public class MarksService {

    private final MarksRepository repository;

    public MarksService(MarksRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MarksResponse add(MarksRequest request) {
        if (repository.existsByStudentIdAndCourseId(request.studentId(), request.courseId())) {
            throw new DuplicateResourceException("Marks already recorded for student " + request.studentId()
                    + " in course " + request.courseId());
        }
        return toResponse(repository.save(new Marks(request.studentId(), request.courseId(), request.marks())));
    }

    public List<MarksResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public List<MarksResponse> getByStudent(Long studentId) {
        return repository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    public List<MarksResponse> getByCourse(Long courseId) {
        return repository.findByCourseId(courseId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public MarksResponse updateMarks(Long marksId, MarksUpdateRequest request) {
        Marks marks = repository.findById(marksId)
                .orElseThrow(() -> new ResourceNotFoundException("Marks entry", marksId));
        marks.setMarks(request.marks());
        return toResponse(repository.save(marks));
    }

    private MarksResponse toResponse(Marks m) {
        return new MarksResponse(m.getMarksId(), m.getStudentId(), m.getCourseId(), m.getMarks(), grade(m.getMarks()));
    }

    static String grade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}
