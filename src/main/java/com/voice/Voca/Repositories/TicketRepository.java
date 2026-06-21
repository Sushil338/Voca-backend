package com.voice.Voca.Repositories;

import com.voice.Voca.Models.Ticket;
import com.voice.Voca.Models.TicketScope;
import com.voice.Voca.Models.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // For Students: Find complaints they authored
    List<Ticket> findByCreatedByIdOrderByCreatedAtDesc(Long studentId);

    List<Ticket> findByScopeNotOrderByCreatedAtDesc(TicketScope scope);

    // For Hostel Admins: Find tickets matching their managed hostels
    List<Ticket> findByHostelIdInOrderByCreatedAtDesc(List<Long> hostelIds);

    // For Department Admins: Find tickets matching their managed departments
    List<Ticket> findByDepartmentIdInOrderByCreatedAtDesc(List<Long> departmentIds);

    // Common filter by Status workflow
    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket>  findAllByOrderByCreatedAtDesc();
}
