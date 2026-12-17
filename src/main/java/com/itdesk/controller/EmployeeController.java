package com.itdesk.controller;

import com.itdesk.model.Employee;
import com.itdesk.model.Department;
import com.itdesk.service.EmployeeService;
import com.itdesk.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService service,
                              DepartmentService departmentService) {
        this.service = service;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        List<Employee> all = service.getAll();
        List<Employee> filtered = all;

        if (search != null && !search.isBlank()) {
            String term = search.toLowerCase(Locale.ROOT);

            filtered = all.stream().filter(employee ->
                contains(employee.getFullName(), term) ||
                contains(employee.getEmployeeNumber(), term) ||
                contains(employee.getEmail(), term) ||
                contains(employee.getDepartment(), term)
            ).toList();
        }

        model.addAttribute("employees", filtered);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("totalEmployees", all.size());
        model.addAttribute("activeEmployees",
            all.stream().filter(e -> "ACTIVE".equals(e.getStatus())).count());
        model.addAttribute("inactiveEmployees",
            all.stream().filter(e -> "INACTIVE".equals(e.getStatus())).count());

        return "employees";
    }

    @GetMapping("/new")
    public String newEmployee(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("pageTitle", "Register Employee");
        model.addAttribute("departments", getActiveDepartments());
        model.addAttribute("legacyDepartment", null);
        return "employee-form";
    }

    @GetMapping("/{id}/edit")
    public String editEmployee(@PathVariable Long id, Model model) {
        Employee employee = service.getById(id);
        List<Department> departments = getActiveDepartments();

        boolean departmentMissing = employee.getDepartment() != null
                && !employee.getDepartment().isBlank()
                && departments.stream().noneMatch(d ->
                    d.getName().equalsIgnoreCase(employee.getDepartment()));

        model.addAttribute("employee", employee);
        model.addAttribute("pageTitle", "Edit Employee");
        model.addAttribute("departments", departments);
        model.addAttribute("legacyDepartment",
                departmentMissing ? employee.getDepartment() : null);

        return "employee-form";
    }

    @PostMapping("/save")
    public String saveEmployee(
            @ModelAttribute Employee employee,
            RedirectAttributes redirect) {

        boolean isNew = employee.getId() == null;

        if (employee.getEmployeeNumber() == null ||
                employee.getEmployeeNumber().isBlank() ||
                employee.getFullName() == null ||
                employee.getFullName().isBlank() ||
                employee.getEmail() == null ||
                employee.getEmail().isBlank()) {

            redirect.addFlashAttribute("error",
                "Employee number, full name and email are required.");

            return isNew ? "redirect:/employees/new"
                : "redirect:/employees/" + employee.getId() + "/edit";
        }

        if (isNew && service.employeeNumberExists(employee.getEmployeeNumber())) {
            redirect.addFlashAttribute("error",
                "That employee number already exists.");
            return "redirect:/employees/new";
        }

        if (isNew && service.emailExists(employee.getEmail())) {
            redirect.addFlashAttribute("error",
                "That email address is already registered.");
            return "redirect:/employees/new";
        }

        if (!isNew) {
            Employee existing = service.getById(employee.getId());

            if (!existing.getEmployeeNumber().equalsIgnoreCase(employee.getEmployeeNumber())
                    && service.employeeNumberExists(employee.getEmployeeNumber())) {
                redirect.addFlashAttribute("error",
                    "That employee number already exists.");
                return "redirect:/employees/" + employee.getId() + "/edit";
            }

            if (existing.getEmail() != null
                    && !existing.getEmail().equalsIgnoreCase(employee.getEmail())
                    && service.emailExists(employee.getEmail())) {
                redirect.addFlashAttribute("error",
                    "That email address is already registered.");
                return "redirect:/employees/" + employee.getId() + "/edit";
            }
        }

        service.save(employee);

        redirect.addFlashAttribute("success",
            isNew ? "Employee registered successfully."
                  : "Employee updated successfully.");

        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String deleteEmployee(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        service.delete(id);
        redirect.addFlashAttribute("success",
            "Employee removed successfully.");

        return "redirect:/employees";
    }

    private List<Department> getActiveDepartments() {
        return departmentService.getAll().stream()
                .filter(d -> "ACTIVE".equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    private boolean contains(String value, String term) {
        return value != null &&
            value.toLowerCase(Locale.ROOT).contains(term);
    }
}
