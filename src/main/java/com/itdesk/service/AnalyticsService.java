package com.itdesk.service;

import com.itdesk.model.Ticket;
import com.itdesk.model.UserAccount;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AnalyticsService {

    private final TicketService ticketService;
    private final UserAccountRepository userRepository;

    public AnalyticsService(TicketService ticketService,
                            UserAccountRepository userRepository) {
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    public Map<String, Object> getAnalytics() {
        List<Ticket> tickets = ticketService.getAllTickets();
        LocalDateTime now = LocalDateTime.now();

        long total = tickets.size();
        long open = count(tickets, Ticket.Status.OPEN);
        long inProgress = count(tickets, Ticket.Status.IN_PROGRESS);
        long resolved = count(tickets, Ticket.Status.RESOLVED);
        long overdue = tickets.stream().filter(Ticket::isOverdue).count();

        List<Ticket> resolvedWithDeadline = tickets.stream()
                .filter(t -> t.getStatus() == Ticket.Status.RESOLVED)
                .filter(t -> t.getResolvedAt() != null)
                .filter(t -> t.getResolutionDueAt() != null)
                .toList();

        long slaMet = resolvedWithDeadline.stream()
                .filter(t -> !t.getResolvedAt().isAfter(t.getResolutionDueAt()))
                .count();

        double slaCompliance = resolvedWithDeadline.isEmpty()
                ? 0
                : (slaMet * 100.0 / resolvedWithDeadline.size());

        double averageResolutionHours = tickets.stream()
                .filter(t -> t.getCreatedAt() != null && t.getResolvedAt() != null)
                .mapToLong(t -> Duration.between(
                        t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average()
                .orElse(0) / 60.0;

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalTickets", total);
        result.put("openTickets", open);
        result.put("progressTickets", inProgress);
        result.put("resolvedTickets", resolved);
        result.put("overdueTickets", overdue);
        result.put("slaCompliance", Math.round(slaCompliance * 10.0) / 10.0);
        result.put("averageResolutionHours",
                Math.round(averageResolutionHours * 10.0) / 10.0);
        result.put("unresolvedTickets", open + inProgress);

        result.put("dailyVolume", buildDailyVolume(tickets));
        result.put("priorityMetrics", buildPriorityMetrics(tickets));
        result.put("technicianMetrics", buildTechnicianMetrics(tickets));

        return result;
    }

    private long count(List<Ticket> tickets, Ticket.Status status) {
        return tickets.stream()
                .filter(t -> t.getStatus() == status)
                .count();
    }

    private List<Map<String, Object>> buildDailyVolume(List<Ticket> tickets) {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM");

        long maximum = 1;

        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);

            long created = tickets.stream()
                    .filter(t -> t.getCreatedAt() != null)
                    .filter(t -> t.getCreatedAt().toLocalDate().equals(day))
                    .count();

            long resolved = tickets.stream()
                    .filter(t -> t.getResolvedAt() != null)
                    .filter(t -> t.getResolvedAt().toLocalDate().equals(day))
                    .count();

            maximum = Math.max(maximum, Math.max(created, resolved));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", day.format(formatter));
            item.put("created", created);
            item.put("resolved", resolved);
            result.add(item);
        }

        for (Map<String, Object> item : result) {
            long created = (long) item.get("created");
            long resolved = (long) item.get("resolved");

            item.put("createdWidth", Math.max(created == 0 ? 2 : 8,
                    (int) (created * 100.0 / maximum)));
            item.put("resolvedWidth", Math.max(resolved == 0 ? 2 : 8,
                    (int) (resolved * 100.0 / maximum)));
        }

        return result;
    }

    private List<Map<String, Object>> buildPriorityMetrics(List<Ticket> tickets) {
        List<Map<String, Object>> result = new ArrayList<>();
        long maximum = 1;

        for (Ticket.Priority priority : Ticket.Priority.values()) {
            long amount = tickets.stream()
                    .filter(t -> t.getPriority() == priority)
                    .count();
            maximum = Math.max(maximum, amount);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", priority.name());
            item.put("count", amount);
            result.add(item);
        }

        for (Map<String, Object> item : result) {
            long amount = (long) item.get("count");
            item.put("width", Math.max(amount == 0 ? 0 : 8,
                    (int) (amount * 100.0 / maximum)));
        }

        return result;
    }

    private List<Map<String, Object>> buildTechnicianMetrics(List<Ticket> tickets) {
        List<Map<String, Object>> result = new ArrayList<>();

        List<UserAccount> technicians =
                userRepository.findByRoleAndActiveTrueOrderByFullNameAsc("TECHNICIAN");

        for (UserAccount technician : technicians) {
            List<Ticket> assigned = tickets.stream()
                    .filter(t -> technician.getUsername().equalsIgnoreCase(
                            t.getAssignedTechnician() == null
                                    ? "" : t.getAssignedTechnician()))
                    .toList();

            long active = assigned.stream()
                    .filter(t -> t.getStatus() != Ticket.Status.RESOLVED)
                    .count();

            long completed = assigned.stream()
                    .filter(t -> t.getStatus() == Ticket.Status.RESOLVED)
                    .count();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", technician.getFullName());
            item.put("username", technician.getUsername());
            item.put("assigned", assigned.size());
            item.put("active", active);
            item.put("resolved", completed);

            result.add(item);
        }

        result.sort((a, b) ->
                Long.compare((long) b.get("active"), (long) a.get("active")));

        return result;
    }
}
