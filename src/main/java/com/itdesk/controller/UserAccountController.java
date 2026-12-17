package com.itdesk.controller;

import com.itdesk.model.UserAccount;
import com.itdesk.service.UserAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/users")
public class UserAccountController {

    private final UserAccountService service;

    public UserAccountController(UserAccountService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                      Model model) {

        model.addAttribute("users", service.search(search));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("totalUsers", service.countAll());
        model.addAttribute("activeUsers", service.countActive());
        model.addAttribute("inactiveUsers", service.countInactive());

        return "users";
    }

    @GetMapping("/new")
    public String create(Model model) {
        UserAccount account = new UserAccount();
        account.setRole("TECHNICIAN");
        account.setActive(true);

        model.addAttribute("account", account);
        model.addAttribute("pageTitle", "Create User Account");

        return "user-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("account", service.getById(id));
        model.addAttribute("pageTitle", "Edit User Account");
        return "user-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute UserAccount account,
                       RedirectAttributes redirect) {

        boolean isNew = account.getId() == null;

        String username = account.getUsername() == null
                ? "" : account.getUsername().trim();

        String fullName = account.getFullName() == null
                ? "" : account.getFullName().trim();

        String email = account.getEmail() == null
                ? "" : account.getEmail().trim();

        if (username.isBlank() || fullName.isBlank() || email.isBlank()) {
            redirect.addFlashAttribute("error",
                    "Username, full name and email are required.");
            return isNew ? "redirect:/users/new"
                    : "redirect:/users/" + account.getId() + "/edit";
        }

        if (isNew && (account.getPassword() == null ||
                account.getPassword().length() < 8)) {
            redirect.addFlashAttribute("error",
                    "Password must contain at least 8 characters.");
            return "redirect:/users/new";
        }

        UserAccount existingUsername = service.findByUsername(username);

        if (existingUsername != null &&
                (isNew || !existingUsername.getId().equals(account.getId()))) {
            redirect.addFlashAttribute("error",
                    "That username is already taken.");
            return isNew ? "redirect:/users/new"
                    : "redirect:/users/" + account.getId() + "/edit";
        }

        UserAccount currentEmail = service.getAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst().orElse(null);

        if (currentEmail != null &&
                (isNew || !currentEmail.getId().equals(account.getId()))) {
            redirect.addFlashAttribute("error",
                    "That email address is already registered.");
            return isNew ? "redirect:/users/new"
                    : "redirect:/users/" + account.getId() + "/edit";
        }

        if (!"ADMIN".equals(account.getRole()) &&
                !"TECHNICIAN".equals(account.getRole())) {
            redirect.addFlashAttribute("error", "Invalid role selected.");
            return isNew ? "redirect:/users/new"
                    : "redirect:/users/" + account.getId() + "/edit";
        }

        account.setUsername(username);
        account.setFullName(fullName);
        account.setEmail(email);

        service.save(account);

        redirect.addFlashAttribute("success",
                isNew ? "User account created successfully."
                      : "User account updated successfully.");

        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Authentication authentication,
                         RedirectAttributes redirect) {

        UserAccount account = service.getById(id);

        if (account.getUsername().equalsIgnoreCase(
                authentication.getName())) {
            redirect.addFlashAttribute("error",
                    "You cannot delete your own account.");
            return "redirect:/users";
        }

        if ("ADMIN".equals(account.getRole()) && account.isActive()) {
            long activeAdmins = service.getAll().stream()
                    .filter(u -> "ADMIN".equals(u.getRole()) && u.isActive())
                    .count();

            if (activeAdmins <= 1) {
                redirect.addFlashAttribute("error",
                        "You cannot delete the last active administrator.");
                return "redirect:/users";
            }
        }

        service.delete(id);

        redirect.addFlashAttribute("success",
                "User account deleted successfully.");

        return "redirect:/users";
    }
}
