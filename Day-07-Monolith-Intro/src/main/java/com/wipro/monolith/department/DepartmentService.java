package com.wipro.monolith.department;

import com.wipro.monolith.common.DuplicateResourceException;
import com.wipro.monolith.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Department module API. The Student and Course modules call getById() directly (a Java method call).
 * In the microservices days this call becomes an HTTP request.
 */
@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Department create(DepartmentRequest request) {
        if (repository.existsByName(request.name())) {
            throw new DuplicateResourceException("Department already exists: " + request.name());
        }
        return repository.save(new Department(request.name()));
    }

    public List<Department> getAll() {
        return repository.findAll();
    }

    public Department getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }

    @Transactional
    public Department update(Long id, DepartmentRequest request) {
        Department department = getById(id);
        repository.findByName(request.name())
                .filter(other -> !other.getDepartmentId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Department already exists: " + request.name());
                });
        department.setName(request.name());
        return repository.save(department);
    }
}
