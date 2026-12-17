package com.itdesk.service;

import com.itdesk.model.Ticket;
import com.itdesk.model.UserAccount;
import com.itdesk.repository.TicketRepository;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SlaMonitoringService {

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userRepository;
    private final EmailNotificationService emailService;
    private final TicketActivityService activityService;

    public SlaMonitoringService(
            TicketRepository ticketRepository,
            UserAccountRepository userRepository,
            EmailNotificationService emailService,
            TicketActivityService activityService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.activityService = activityService;
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 15000)
    @Transactional
    public void monitorTickets() {
        LocalDateTime now = LocalDateTime.now();

        List<Ticket> tickets = ticketRepository.findAll();

        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == Ticket.Status.RESOLVED
                    || ticket.getResolutionDueAt() == null) {
                continue;
            }

            LocalDateTime deadline = ticket.getResolutionDueAt();

            if (ticket.getSlaWarningSentAt() == null
                    && deadline.isAfter(now)
                    && !deadline.isAfter(now.plusHours(1))) {
                sendDeadlineWarning(ticket, deadline);
            }

            if (ticket.getPriority() == Ticket.Priority.CRITICAL
                    && ticket.isOverdue()
                    && ticket.getSlaEscalatedAt() == null) {
                escalateCriticalTicket(ticket);
            }
        }
    }

    private void sendDeadlineWarning(Ticket ticket, LocalDateTime deadline) {
        Set<String> recipients = new LinkedHashSet<>();

        if (ticket.getAssignedTechnician() != null
                && !ticket.getAssignedTechnician().isBlank()) {
            recipients.add(ticket.getAssignedTechnician());
        } else {
            recipients.addAll(getAdministratorUsernames());
        }

        String subject = "SLA warning: Ticket #" + ticket.getId();

        String message = """
                IT DESK - SLA DEADLINE WARNING

                Ticket: #%d
                Title: %s
                Priority: %s
                Status: %s
                Deadline: %s

                This ticket is approaching its resolution deadline.
                Please take action before the SLA expires.
                """.formatted(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getPriority(),
                ticket.getStatus(),
                deadline
        );

        boolean delivered = false;

        for (String username : recipients) {
            delivered |= emailService.notifyAccount(username, subject, message);
        }

        if (delivered) {
            ticket.setSlaWarningSentAt(LocalDateTime.now());

            activityService.log(
                    ticket.getId(),
                    "SYSTEM",
                    "SLA WARNING",
                    "Deadline warning sent. Resolution deadline: " + deadline
            );

            System.out.println("SLA warning recorded for ticket #" + ticket.getId());
        }
    }

    private void escalateCriticalTicket(Ticket ticket) {
        Set<String> recipients = new LinkedHashSet<>(getAdministratorUsernames());

        if (ticket.getAssignedTechnician() != null
                && !ticket.getAssignedTechnician().isBlank()) {
            recipients.add(ticket.getAssignedTechnician());
        }

        String subject = "CRITICAL SLA ESCALATION: Ticket #" + ticket.getId();

        String message = """
                IT DESK - CRITICAL SLA ESCALATION

                IMMEDIATE ATTENTION REQUIRED

                Ticket: #%d
                Title: %s
                Priority: %s
                Status: %s
                Assigned technician: %s
                Deadline: %s

                This critical ticket has exceeded its SLA resolution deadline.

                Please investigate and take immediate action.
                """.formatted(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getAssignedTechnician() == null
                        ? "Unassigned" : ticket.getAssignedTechnician(),
                ticket.getResolutionDueAt()
        );

        boolean delivered = false;

        for (String username : recipients) {
            delivered |= emailService.notifyAccount(username, subject, message);
        }

        if (delivered) {
            ticket.setSlaEscalatedAt(LocalDateTime.now());

            activityService.log(
                    ticket.getId(),
                    "SYSTEM",
                    "CRITICAL SLA ESCALATION",
                    "Critical ticket exceeded its SLA deadline. Escalation notifications sent."
            );

            System.out.println("Critical ticket #" + ticket.getId() + " escalated.");
        }
    }

    private List<String> getAdministratorUsernames() {
        return userRepository.findAll().stream()
                .filter(UserAccount::isActive)
                .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
                .map(UserAccount::getUsername)
                .filter(username -> username != null && !username.isBlank())
                .toList();
    }
}
