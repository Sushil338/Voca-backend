package com.voice.Voca.Services;

import com.voice.Voca.Models.AuditLog;
import com.voice.Voca.Models.Notification;
import com.voice.Voca.Models.Ticket;
import com.voice.Voca.Models.User;
import com.voice.Voca.Repositories.AuditLogRepository;
import com.voice.Voca.Repositories.NotificationRepository;
import com.voice.Voca.Repositories.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DeanService {

    private final TicketRepository ticketRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    public User revealAnonymityIdentity(Long ticketId, String justificationReason, UserPrincipal deanPrincipal) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Target grievance ticket record absent"));

        if (justificationReason == null || justificationReason.trim().isEmpty()) {
            throw new RuntimeException("A formal justification reason is strictly required to initiate an identity investigation.");
        }

        // Commit tracking instance to the database
        AuditLog authorizationLog = AuditLog.builder()
                .dean(deanPrincipal.getUser())
                .ticket(ticket)
                .reason(justificationReason)
                .revealedAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(authorizationLog);

        notificationRepository.save(Notification.builder()
                .user(ticket.getCreatedBy())
                .message("Dean admin reviewed the identity mask on your ticket. Reason: " + justificationReason)
                .createdAt(LocalDateTime.now())
                .build());

        return ticket.getCreatedBy();
    }
}
