package com.itdesk.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private String requester;

    private String assignedTechnician;

    @Column(length = 2000)
    private String resolutionNotes;

    private LocalDateTime resolvedAt;
    private LocalDateTime resolutionDueAt;

    private LocalDateTime slaWarningSentAt;
    private LocalDateTime slaEscalatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.OPEN;

    private LocalDateTime createdAt;

    public LocalDateTime getResolutionDueAt() {
        return resolutionDueAt;
    }

    public void setResolutionDueAt(LocalDateTime resolutionDueAt) {
        this.resolutionDueAt = resolutionDueAt;
    }

    public LocalDateTime getSlaWarningSentAt() {
        return slaWarningSentAt;
    }

    public void setSlaWarningSentAt(LocalDateTime slaWarningSentAt) {
        this.slaWarningSentAt = slaWarningSentAt;
    }

    public LocalDateTime getSlaEscalatedAt() {
        return slaEscalatedAt;
    }

    public void setSlaEscalatedAt(LocalDateTime slaEscalatedAt) {
        this.slaEscalatedAt = slaEscalatedAt;
    }

    public boolean isOverdue() {
        return status != Status.RESOLVED
                && resolutionDueAt != null
                && LocalDateTime.now().isAfter(resolutionDueAt);
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum Status {
        OPEN, IN_PROGRESS, RESOLVED
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getRequester() { return requester; }
    public String getAssignedTechnician() { return assignedTechnician; }
    public String getResolutionNotes() { return resolutionNotes; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setRequester(String requester) { this.requester = requester; }
    public void setAssignedTechnician(String assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }
    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    public void setStatus(Status status) {
        this.status = status;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
