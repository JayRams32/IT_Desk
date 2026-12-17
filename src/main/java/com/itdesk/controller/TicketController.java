package com.itdesk.controller;

import com.itdesk.model.Ticket;
import com.itdesk.service.TicketService;
import com.itdesk.service.TicketActivityService;
import com.itdesk.service.EmailNotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketActivityService activityService;
    private final EmailNotificationService emailService;

    public TicketController(
            TicketService ticketService,
            TicketActivityService activityService,
            EmailNotificationService emailService) {
        this.ticketService = ticketService;
        this.activityService = activityService;
        this.emailService = emailService;
    }

    @PostMapping
    public String createTicket(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(defaultValue = "MEDIUM") String priority,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Ticket.Priority.valueOf(priority);

            ticketService.create(
                    title, description, authentication.getName(), priority);

            emailService.notifyAccount(authentication.getName(),
                    "Support ticket created: " + title,
                    "Your support ticket has been created successfully.\n\n"
                            + "Title: " + title + "\n"
                            + "Priority: " + priority + "\n"
                            + "Description: " + description);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Support ticket created successfully.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Invalid ticket details or priority.");
        }

        return redirectHome(authentication);
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam Ticket.Status status,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (!canManageTicket(id, authentication)) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "You are not authorised to update this ticket.");
                return redirectHome(authentication);
            }

            ticketService.updateStatus(id, status);

            activityService.log(id, authentication.getName(),
                    "STATUS UPDATED", "Ticket status changed to " + status);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Ticket status updated.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return redirectHome(authentication);
    }

    @PostMapping("/{id}/assign")
    public String assignTechnician(
            @PathVariable Long id,
            @RequestParam String technician,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Only administrators can assign tickets.");
            return redirectHome(authentication);
        }

        try {
            ticketService.assign(id, technician);

            if (technician != null && !technician.isBlank()) {
                emailService.notifyAccount(technician,
                        "A support ticket has been assigned to you",
                        "A support ticket has been assigned to your account.\n"
                                + "Ticket ID: #" + id);
            }

            activityService.log(id, authentication.getName(),
                    "ASSIGNMENT UPDATED",
                    technician == null || technician.isBlank()
                            ? "Ticket unassigned."
                            : "Assigned to " + technician);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Technician assignment updated.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return redirectHome(authentication);
    }

    @PostMapping("/{id}/resolution")
    public String saveResolution(
            @PathVariable Long id,
            @RequestParam(required = false) String resolutionNotes,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (!canManageTicket(id, authentication)) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "You are not authorised to resolve this ticket.");
                return redirectHome(authentication);
            }

            ticketService.updateResolutionNotes(id, resolutionNotes);

            String requester = ticketService.getTicket(id).getRequester();

            emailService.notifyAccount(
                    requester,
                    "Support ticket resolved: #" + id,
                    "Your support ticket has been marked as resolved.\n\n"
                            + "Resolution notes: "
                            + (resolutionNotes == null || resolutionNotes.isBlank()
                            ? "No resolution notes supplied." : resolutionNotes));

            activityService.log(id, authentication.getName(),
                    "TICKET RESOLVED", resolutionNotes);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resolution notes saved and ticket marked resolved.");

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage());
        }

        return redirectHome(authentication);
    }

    private boolean canManageTicket(Long id, Authentication authentication) {
        return isAdmin(authentication)
                || ticketService.isAssignedTo(id, authentication.getName());
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private String redirectHome(Authentication authentication) {
        return isAdmin(authentication)
                ? "redirect:/"
                : "redirect:/workspace";
    }
}
