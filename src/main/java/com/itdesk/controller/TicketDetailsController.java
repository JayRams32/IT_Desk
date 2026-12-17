package com.itdesk.controller;

import com.itdesk.repository.TicketRepository;
import com.itdesk.service.TicketActivityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class TicketDetailsController {

    private final TicketRepository ticketRepository;
    private final TicketActivityService activityService;

    public TicketDetailsController(
            TicketRepository ticketRepository,
            TicketActivityService activityService) {
        this.ticketRepository = ticketRepository;
        this.activityService = activityService;
    }

    @GetMapping("/tickets/{id}")
    public String ticketDetails(@PathVariable Long id, Model model) {
        var ticket = ticketRepository.findById(id);

        if (ticket.isEmpty()) {
            return "redirect:/";
        }

        model.addAttribute("ticket", ticket.get());
        model.addAttribute("activities",
                activityService.getTicketActivities(id));

        return "ticket-details";
    }
}
