package com.itdesk.repository;

import com.itdesk.model.TicketActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketActivityRepository extends JpaRepository<TicketActivity, Long> {
    List<TicketActivity> findAllByOrderByCreatedAtDesc();
    List<TicketActivity> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
