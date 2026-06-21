package com.voice.Voca.Repositories;

import com.voice.Voca.Models.TicketUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketUpvoteRepository extends JpaRepository<TicketUpvote, Long> {
    // Returns true if a user already upvoted this exact ticket
    boolean existsByTicketIdAndUserId(Long ticketId, Long userId);

    List<TicketUpvote> findByTicketId(Long ticketId);
}
