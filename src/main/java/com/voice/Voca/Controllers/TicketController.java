package com.voice.Voca.Controllers;

import com.voice.Voca.DTO.TicketResponse;
import com.voice.Voca.DTO.TicketCreationRequest;
import com.voice.Voca.DTO.TicketUpdateRequest;
import com.voice.Voca.Models.Ticket;
import com.voice.Voca.Services.UserPrincipal;
import com.voice.Voca.Services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<TicketResponse> createTicket(
            @RequestBody TicketCreationRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Ticket ticket = ticketService.createTicket(request, currentUser);
        return ResponseEntity.ok(TicketResponse.from(ticket, true));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<TicketResponse>> getDashboard(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ticketService.getDashboardTickets(currentUser).stream()
                .map(t -> TicketResponse.from(t, ticketService.canSeeCreatedBy(t, currentUser)))
                .toList());
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<TicketResponse>> getMyTickets(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ticketService.getMyTickets(currentUser).stream()
                .map(t -> TicketResponse.from(t, true))
                .toList());
    }

    @PostMapping("/{ticketId}/upvote")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<String> upvoteTicket(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ticketService.upvoteTicket(ticketId, currentUser);
        return ResponseEntity.ok("Ticket upvoted successfully.");
    }

    @PutMapping("/{ticketId}/status")
    @PreAuthorize("hasAnyRole('HOSTEL_ADMIN', 'DEPARTMENT_ADMIN', 'DEAN_ADMIN')")
    public ResponseEntity<TicketResponse> updateTicketStatus(
            @PathVariable Long ticketId,
            @RequestBody TicketUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal adminUser) {
        Ticket ticket = ticketService.updateTicketStatus(ticketId, request, adminUser);
        return ResponseEntity.ok(TicketResponse.from(ticket, ticketService.canSeeCreatedBy(ticket, adminUser)));
    }
}
