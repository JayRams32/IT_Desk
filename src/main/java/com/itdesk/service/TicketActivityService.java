package com.itdesk.service;

import com.itdesk.model.TicketActivity;
import com.itdesk.repository.TicketActivityRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TicketActivityService {

    private final TicketActivityRepository repository;

    public TicketActivityService(TicketActivityRepository repository) {
        this.repository = repository;
    }

    public void log(Long ticketId, String actor, String action, String details) {
        TicketActivity activity = new TicketActivity();
        activity.setTicketId(ticketId);
        activity.setPerformedBy(actor);
        activity.setAction(action);
        activity.setDetails(details);
        repository.save(activity);
    }

    public List<TicketActivity> getAllActivities() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public List<TicketActivity> getTicketActivities(Long ticketId) {
        return repository.findByTicketIdOrderByCreatedAtDesc(ticketId);
    }
}
