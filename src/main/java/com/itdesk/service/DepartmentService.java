package com.itdesk.service;

import com.itdesk.model.Department;
import com.itdesk.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public List<Department> getAll() {
        return repository.findAll();
    }

    public List<Department> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }
        return repository.findByNameContainingIgnoreCase(keyword);
    }

    public Department getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    public Department save(Department department) {
        return repository.save(department);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public boolean nameExists(String name) {
        return repository.existsByNameIgnoreCase(name);
    }

    public boolean nameExistsForAnotherDepartment(String name, Long id) {
        return repository.existsByNameIgnoreCaseAndIdNot(name, id);
    }

    public long countAll() {
        return repository.count();
    }

    public long countActive() {
        return repository.findAll().stream()
                .filter(d -> "ACTIVE".equalsIgnoreCase(d.getStatus()))
                .count();
    }

    public long countInactive() {
        return repository.findAll().stream()
                .filter(d -> "INACTIVE".equalsIgnoreCase(d.getStatus()))
                .count();
    }
}
