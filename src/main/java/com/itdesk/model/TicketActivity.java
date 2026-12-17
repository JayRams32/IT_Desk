package com.itdesk.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_activities")
public class TicketActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ticketId;
    private String performedBy;
    private String action;

    @Column(length = 2000)
    private String details;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getTicketId() { return ticketId; }
    public String getPerformedBy() { return performedBy; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public void setAction(String action) { this.action = action; }
    public void setDetails(String details) { this.details = details; }
}
