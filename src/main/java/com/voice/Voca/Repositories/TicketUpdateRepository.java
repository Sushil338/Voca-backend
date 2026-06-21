package com.voice.Voca.Repositories;

import com.voice.Voca.Models.TicketUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface TicketUpdateRepository extends JpaRepository<TicketUpdate, Long> {
    List<TicketUpdate> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}