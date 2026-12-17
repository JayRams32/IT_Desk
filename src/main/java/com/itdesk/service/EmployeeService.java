package com.itdesk.service;

import com.itdesk.model.Employee;
import com.itdesk.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<Employee> getAll() {
        return repository.findAll();
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee save(Employee employee) {
        return repository.save(employee);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public boolean employeeNumberExists(String number) {
        return repository.existsByEmployeeNumberIgnoreCase(number);
    }

    public boolean emailExists(String email) {
        return email != null && !email.isBlank()
                && repository.existsByEmailIgnoreCase(email);
    }

    public long countAll() {
        return repository.count();
    }

    public long countActive() {
        return repository.findAll().stream()
                .filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus())).count();
    }

    public long countInactive() {
        return repository.findAll().stream()
                .filter(e -> "INACTIVE".equalsIgnoreCase(e.getStatus())).count();
    }
}
