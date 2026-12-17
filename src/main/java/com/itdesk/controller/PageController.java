package com.itdesk.controller;

import com.itdesk.model.Ticket;
import com.itdesk.service.TicketService;
import com.itdesk.service.TicketActivityService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class PageController {

    private final TicketService ticketService;
    private final TicketActivityService activityService;

    public PageController(TicketService ticketService,
                          TicketActivityService activityService) {
        this.ticketService = ticketService;
        this.activityService = activityService;
    }

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        if (isTechnician(authentication)) {
            return "redirect:/workspace";
        }

        int pageSize = 10;

        var filteredTickets =
                ticketService.getFilteredTickets(search, status, priority);

        int totalPages = Math.max(1,
                (int) Math.ceil((double) filteredTickets.size() / pageSize));

        page = Math.max(0, Math.min(page, totalPages - 1));

        int fromIndex = Math.min(page * pageSize, filteredTickets.size());
        int toIndex = Math.min(fromIndex + pageSize, filteredTickets.size());

        model.addAttribute("tickets",
                filteredTickets.subList(fromIndex, toIndex));

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("hasPrevious", page > 0);
        model.addAttribute("hasNext", page < totalPages - 1);
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);

        model.addAttribute("totalTickets", ticketService.countAll());
        model.addAttribute("overdueTickets", ticketService.countOverdueTickets());
        model.addAttribute("openTickets",
                ticketService.countByStatus(Ticket.Status.OPEN));
        model.addAttribute("progressTickets",
                ticketService.countByStatus(Ticket.Status.IN_PROGRESS));
        model.addAttribute("resolvedTickets",
                ticketService.countByStatus(Ticket.Status.RESOLVED));

        model.addAttribute("priorities", Ticket.Priority.values());
        model.addAttribute("statuses", Ticket.Status.values());
        model.addAttribute("technicians", ticketService.getActiveTechnicians());
        model.addAttribute("activities", activityService.getAllActivities());

        return "dashboard";
    }

    @GetMapping("/workspace")
    public String technicianWorkspace(
            Authentication authentication,
            Model model) {

        if (!isTechnician(authentication)) {
            return "redirect:/";
        }

        List<Ticket> assigned =
                ticketService.getAssignedTickets(authentication.getName());

        List<Ticket> active = assigned.stream()
                .filter(ticket -> ticket.getStatus() != Ticket.Status.RESOLVED)
                .toList();

        List<Ticket> resolved = assigned.stream()
                .filter(ticket -> ticket.getStatus() == Ticket.Status.RESOLVED)
                .toList();

        long open = assigned.stream()
                .filter(ticket -> ticket.getStatus() == Ticket.Status.OPEN)
                .count();

        long inProgress = assigned.stream()
                .filter(ticket -> ticket.getStatus() == Ticket.Status.IN_PROGRESS)
                .count();

        long overdue = active.stream()
                .filter(Ticket::isOverdue)
                .count();

        model.addAttribute("username", authentication.getName());
        model.addAttribute("assignedCount", assigned.size());
        model.addAttribute("activeCount", active.size());
        model.addAttribute("openCount", open);
        model.addAttribute("inProgressCount", inProgress);
        model.addAttribute("resolvedCount", resolved.size());
        model.addAttribute("overdueCount", overdue);

        model.addAttribute("activeTickets", active);
        model.addAttribute("resolvedTickets", resolved);
        model.addAttribute("statuses", Ticket.Status.values());

        return "workspace";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    private boolean isTechnician(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_TECHNICIAN"));
    }
}
