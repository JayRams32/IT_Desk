package com.itdesk.repository;

import com.itdesk.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmployeeNumberIgnoreCase(String employeeNumber);

    boolean existsByEmailIgnoreCase(String email);

    List<Employee> findByEmployeeNumberIgnoreCase(String employeeNumber);
}
