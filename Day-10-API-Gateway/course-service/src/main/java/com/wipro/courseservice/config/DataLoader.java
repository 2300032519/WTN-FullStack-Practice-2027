package com.wipro.courseservice.config;

import com.wipro.courseservice.entity.Course;
import com.wipro.courseservice.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Sample data, loaded only when the database is empty.
 * Department ids 1 = CSE, 2 = ECE, 3 = IT match the data in the Student Service.
 * It writes straight to the repository, so this service starts even when the Student Service is down.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final CourseRepository repository;

    public DataLoader(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Course("Java Programming", 4, 1L));
        repository.save(new Course("DBMS", 3, 1L));
        repository.save(new Course("Digital Electronics", 3, 2L));
        repository.save(new Course("Web Technologies", 3, 3L));
        repository.save(new Course("Data Structures", 4, 1L));
    }
}
