package com.wipro.marksservice.config;

import com.wipro.marksservice.entity.Marks;
import com.wipro.marksservice.repository.MarksRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Sample data, loaded only when the database is empty.
 * Student ids 1-6 and course ids 1-5 match the data in the Student and Course services.
 * It writes straight to the repository, so this service starts even when the other services are down.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final MarksRepository repository;

    public DataLoader(MarksRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        save(1L, 1L, 88);  save(1L, 2L, 92);  save(1L, 5L, 79);
        save(2L, 3L, 72);
        save(3L, 4L, 65);
        save(4L, 1L, 91);  save(4L, 2L, 85);
        save(5L, 3L, 78);
        save(6L, 1L, 95);  save(6L, 5L, 90);
    }

    private void save(Long studentId, Long courseId, double marks) {
        repository.save(new Marks(studentId, courseId, marks));
    }
}
