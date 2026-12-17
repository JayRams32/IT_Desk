package com.itdesk.controller;

import com.itdesk.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PasswordResetController {

    private final PasswordResetService resetService;

    public PasswordResetController(PasswordResetService resetService) {
        this.resetService = resetService;
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String sendReset(
            @RequestParam String email,
            HttpServletRequest request,
            Model model) {

        String baseUrl = request.getScheme() + "://" +
                request.getServerName() + ":" +
                request.getServerPort();

        try {
            resetService.sendResetLink(email, baseUrl);
        } catch (Exception e) {
            System.err.println("Password reset email failed: " + e.getMessage());
        }

        model.addAttribute("message",
                "If an active account exists for that email, a reset link has been sent.");
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPage(
            @RequestParam String token,
            Model model) {

        if (!resetService.isValid(token)) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset-password";
        }

        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(
            @RequestParam String token,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        if (password.length() < 8) {
            model.addAttribute("error", "Password must contain at least 8 characters.");
            model.addAttribute("token", token);
            return "reset-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("token", token);
            return "reset-password";
        }

        if (!resetService.resetPassword(token, password)) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset-password";
        }

        return "redirect:/login?resetSuccess";
    }
}
