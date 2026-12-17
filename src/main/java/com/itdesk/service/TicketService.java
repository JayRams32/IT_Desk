package com.itdesk.service;

import com.itdesk.model.Ticket;
import com.itdesk.model.UserAccount;
import com.itdesk.repository.TicketRepository;
import com.itdesk.repository.UserAccountRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repository;
    private final UserAccountRepository userRepository;

    public TicketService(TicketRepository repository,
                         UserAccountRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public Ticket saveTicket(Ticket ticket) {
        return repository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public List<Ticket> getFilteredTickets(String search, String status, String priority) {
        return getAllTickets().stream()
                .filter(ticket -> search == null || search.isBlank()
                        || (ticket.getTitle() != null && ticket.getTitle().toLowerCase().contains(search.toLowerCase()))
                        || (ticket.getRequester() != null && ticket.getRequester().toLowerCase().contains(search.toLowerCase()))
                        || (ticket.getDescription() != null && ticket.getDescription().toLowerCase().contains(search.toLowerCase())))
                .filter(ticket -> status == null || status.isBlank()
                        || ticket.getStatus().name().equals(status))
                .filter(ticket -> priority == null || priority.isBlank()
                        || ticket.getPriority().name().equals(priority))
                .toList();
    }

    public List<Ticket> getAssignedTickets(String username) {
        return getAllTickets().stream()
                .filter(ticket -> ticket.getAssignedTechnician() != null)
                .filter(ticket -> ticket.getAssignedTechnician().equalsIgnoreCase(username))
                .toList();
    }

    public boolean isAssignedTo(Long id, String username) {
        return repository.findById(id)
                .map(ticket -> ticket.getAssignedTechnician() != null
                        && ticket.getAssignedTechnician().equalsIgnoreCase(username))
                .orElse(false);
    }

    public Ticket getTicket(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found."));
    }

    public long countOverdueTickets() {
        return getAllTickets().stream()
                .filter(Ticket::isOverdue)
                .count();
    }

    public long countAll() {
        return repository.count();
    }

    public long countByStatus(Ticket.Status status) {
        return repository.countByStatus(status);
    }

    public List<UserAccount> getActiveTechnicians() {
        return userRepository.findByRoleAndActiveTrueOrderByFullNameAsc("TECHNICIAN");
    }

    public void create(String title, String description, String requester, String priority) {
        if (title == null || title.isBlank()
                || description == null || description.isBlank()) {
            throw new IllegalArgumentException("Title and description are required.");
        }

        Ticket ticket = new Ticket();
        ticket.setTitle(title.trim());
        ticket.setDescription(description.trim());
        ticket.setRequester(requester);
        ticket.setPriority(Ticket.Priority.valueOf(priority));

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime deadline = switch (ticket.getPriority()) {
            case CRITICAL -> now.plusHours(4);
            case HIGH -> now.plusHours(8);
            case MEDIUM -> now.plusHours(24);
            case LOW -> now.plusHours(72);
        };

        ticket.setResolutionDueAt(deadline);
        ticket.setStatus(Ticket.Status.OPEN);

        repository.save(ticket);
    }

    @Transactional
    public void updateStatus(Long id, Ticket.Status status) {
        Ticket ticket = getTicket(id);

        ticket.setStatus(status);
        ticket.setResolvedAt(status == Ticket.Status.RESOLVED
                ? (ticket.getResolvedAt() == null
                    ? LocalDateTime.now() : ticket.getResolvedAt())
                : null);
    }

    @Transactional
    public void assign(Long id, String username) {
        Ticket ticket = getTicket(id);

        if (username == null || username.isBlank()) {
            ticket.setAssignedTechnician(null);
            return;
        }

        UserAccount technician = userRepository.findByUsernameIgnoreCase(username.trim())
                .filter(UserAccount::isActive)
                .filter(user -> "TECHNICIAN".equalsIgnoreCase(user.getRole()))
                .orElseThrow(() ->
                        new IllegalArgumentException("Select an active technician account."));

        ticket.setAssignedTechnician(technician.getUsername());
    }

    @Transactional
    public void updateResolutionNotes(Long id, String notes) {
        Ticket ticket = getTicket(id);

        if (notes != null && notes.length() > 2000) {
            throw new IllegalArgumentException(
                    "Resolution notes cannot exceed 2000 characters.");
        }

        ticket.setResolutionNotes(
                notes == null || notes.isBlank() ? null : notes.trim());

        if (ticket.getStatus() != Ticket.Status.RESOLVED) {
            ticket.setStatus(Ticket.Status.RESOLVED);
            ticket.setResolvedAt(LocalDateTime.now());
        } else if (ticket.getResolvedAt() == null) {
            ticket.setResolvedAt(LocalDateTime.now());
        }
    }
}
