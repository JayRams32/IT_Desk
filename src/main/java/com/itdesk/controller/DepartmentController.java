package com.itdesk.controller;

import com.itdesk.model.Department;
import com.itdesk.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping("/departments")
    public String departments(@RequestParam(required = false) String keyword,
                              Model model) {
        model.addAttribute("departments", service.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalDepartments", service.countAll());
        model.addAttribute("activeDepartments", service.countActive());
        model.addAttribute("inactiveDepartments", service.countInactive());
        return "departments";
    }

    @GetMapping("/departments/new")
    public String newDepartment(Model model) {
        Department department = new Department();
        department.setStatus("ACTIVE");
        model.addAttribute("department", department);
        model.addAttribute("pageTitle", "Add Department");
        return "department-form";
    }

    @GetMapping("/departments/{id}/edit")
    public String editDepartment(@PathVariable Long id, Model model) {
        model.addAttribute("department", service.getById(id));
        model.addAttribute("pageTitle", "Edit Department");
        return "department-form";
    }

    @PostMapping("/departments/save")
    public String saveDepartment(@ModelAttribute Department department,
                                 RedirectAttributes redirectAttributes) {

        String name = department.getName() == null
                ? "" : department.getName().trim();

        if (name.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Department name is required.");
            return "redirect:/departments/new";
        }

        boolean duplicate = department.getId() == null
                ? service.nameExists(name)
                : service.nameExistsForAnotherDepartment(name, department.getId());

        if (duplicate) {
            redirectAttributes.addFlashAttribute("error",
                    "A department with that name already exists.");
            return department.getId() == null
                    ? "redirect:/departments/new"
                    : "redirect:/departments/" + department.getId() + "/edit";
        }

        department.setName(name);

        if (!"INACTIVE".equalsIgnoreCase(department.getStatus())) {
            department.setStatus("ACTIVE");
        } else {
            department.setStatus("INACTIVE");
        }

        service.save(department);
        redirectAttributes.addFlashAttribute("success", "Department saved successfully.");
        return "redirect:/departments";
    }

    @PostMapping("/departments/{id}/delete")
    public String deleteDepartment(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("success", "Department deleted successfully.");
        return "redirect:/departments";
    }
}
