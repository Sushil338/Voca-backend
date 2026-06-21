package com.voice.Voca.Services;

import com.voice.Voca.DTO.TicketCreationRequest;
import com.voice.Voca.DTO.TicketUpdateRequest;
import com.voice.Voca.Models.*;
import com.voice.Voca.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final HostelRepository hostelRepository;
    private final DepartmentRepository departmentRepository;
    private final TicketUpvoteRepository ticketUpvoteRepository;
    private final TicketUpdateRepository ticketUpdateRepository;
    private final NotificationRepository notificationRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public Ticket createTicket(TicketCreationRequest request, UserPrincipal currentUser) {
        User student = currentUser.getUser();
        TicketScope scope = parseScope(request.getScope());

        Hostel hostel = null;
        if (scope == TicketScope.HOSTEL) {
            if (request.getHostelId() == null) {
                throw new RuntimeException("Hostel selection is required for hostel complaints.");
            }
            hostel = hostelRepository.findById(request.getHostelId())
                    .orElseThrow(() -> new RuntimeException("Hostel not found with ID: " + request.getHostelId()));
        }

        Department department = null;
        if (scope == TicketScope.DEPARTMENT) {
            if (request.getDepartmentId() == null) {
                throw new RuntimeException("Department selection is required for department complaints.");
            }
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found with ID: " + request.getDepartmentId()));
        }

        if (scope == TicketScope.CAMPUS && (request.getLocation() == null || request.getLocation().trim().isEmpty())) {
            throw new RuntimeException("Location is required for campus area complaints.");
        }

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .scope(scope)
                .category(normalizeCategory(request.getCategory()))
                .location(cleanText(request.getLocation()))
                .imageUrl(cleanText(request.getImageUrl()))
                .isAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false)
                .status(TicketStatus.ACTIVE)
                .createdBy(student)
                .hostel(hostel)
                .department(department)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        webSocketService.broadcastTicketUpdate(ticket);
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getDashboardTickets(UserPrincipal currentUser) {
        User user = currentUser.getUser();

        if (user.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.DEAN_ADMIN)) {
            return sortTickets(ticketRepository.findAll());
        }

        List<Ticket> visibleTickets = new ArrayList<>();

        if (user.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.HOSTEL_ADMIN)) {
            List<Long> hostelIds = user.getManagedHostels().stream()
                    .map(Hostel::getId)
                    .collect(Collectors.toList());
            if (!hostelIds.isEmpty()) {
                visibleTickets.addAll(ticketRepository.findByHostelIdInOrderByCreatedAtDesc(hostelIds));
            }
        }

        // DEPARTMENT_ADMIN scopes visibility to all matching managed academic domains
        if (user.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.DEPARTMENT_ADMIN)) {
            List<Long> deptIds = user.getManagedDepartments().stream()
                    .map(Department::getId)
                    .collect(Collectors.toList());
            if (!deptIds.isEmpty()) {
                visibleTickets.addAll(ticketRepository.findByDepartmentIdInOrderByCreatedAtDesc(deptIds));
            }
        }

        if (user.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.STUDENT)) {
            visibleTickets.addAll(ticketRepository.findAllByOrderByCreatedAtDesc());
        }

        return sortTickets(new ArrayList<>(new LinkedHashSet<>(visibleTickets)));
    }

    @Transactional(readOnly = true)
    public List<Ticket> getMyTickets(UserPrincipal currentUser) {
        return ticketRepository.findByCreatedByIdOrderByCreatedAtDesc(currentUser.getId());
    }

    public boolean canSeeCreatedBy(Ticket ticket, UserPrincipal viewer) {
        if (ticket.getIsAnonymous() == null || !ticket.getIsAnonymous()) {
            return true;
        }
        if (ticket.getCreatedBy() != null && ticket.getCreatedBy().getId().equals(viewer.getId())) {
            return true;
        }
        return viewer.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DEAN_ADMIN"));
    }

    @Transactional
    public void upvoteTicket(Long ticketId, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with ID: " + ticketId));
        User user = currentUser.getUser();

        if (ticketUpvoteRepository.existsByTicketIdAndUserId(ticketId, user.getId())) {
            throw new RuntimeException("You have already upvoted this ticket.");
        }

        TicketUpvote upvote = TicketUpvote.builder()
                .ticket(ticket)
                .user(user)
                .upvotedAt(LocalDateTime.now())
                .build();
        ticketUpvoteRepository.save(upvote);

        // Safely increment upvote tally counter cache
        webSocketService.broadcastTicketUpdate(ticket);
        ticket.setUpvoteCount(ticket.getUpvoteCount() + 1);
        ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, TicketUpdateRequest request, UserPrincipal adminUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        User actingAdmin = adminUser.getUser();

        if (!canManageTicket(ticket, actingAdmin)) {
            throw new RuntimeException("You do not have permission to update this ticket.");
        }

        TicketStatus newStatus = TicketStatus.valueOf(request.getStatus().toUpperCase());
        ticket.setStatus(newStatus);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setLatestAdminImageUrl(cleanText(request.getImageUrl()));

        TicketUpdate updateLog = TicketUpdate.builder()
                .ticket(ticket)
                .admin(actingAdmin)
                .message(request.getMessage())
                .imageUrl(cleanText(request.getImageUrl()))
                .createdAt(LocalDateTime.now())
                .build();
        ticketUpdateRepository.save(updateLog);

        Ticket savedTicket = ticketRepository.save(ticket);

        webSocketService.sendTicketUpdate(ticket.getCreatedBy().getId(), savedTicket);
        for (TicketUpvote upvote : ticketUpvoteRepository.findByTicketId(ticketId)) {
            webSocketService.sendTicketUpdate(upvote.getUser().getId(), savedTicket);
        }

        Set<Long> notifiedUserIds = new LinkedHashSet<>();
        createNotificationIfNeeded(ticket.getCreatedBy(), notifiedUserIds,
                "Your ticket status updated to [" + newStatus + "] - " + request.getMessage());

        for (TicketUpvote upvote : ticketUpvoteRepository.findByTicketId(ticketId)) {
            createNotificationIfNeeded(upvote.getUser(), notifiedUserIds,
                    "A ticket you upvoted is now [" + newStatus + "] - " + ticket.getTitle());
        }

        return savedTicket;
    }

    private void createNotificationIfNeeded(User recipient, Set<Long> notifiedUserIds, String message) {
        if (recipient == null || recipient.getId() == null || notifiedUserIds.contains(recipient.getId())) {
            return;
        }

        boolean isAdmin = recipient.getRoles().stream().anyMatch(role -> role.getRoleName() != RoleName.STUDENT);
        if (isAdmin) {
            return;
        }

        notifiedUserIds.add(recipient.getId());
        notificationRepository.save(Notification.builder()
                .user(recipient)
                .message(message)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private TicketScope parseScope(String rawScope) {
        if (rawScope == null || rawScope.trim().isEmpty()) {
            throw new RuntimeException("Complaint scope is required.");
        }
        try {
            return TicketScope.valueOf(rawScope.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new RuntimeException("Invalid complaint scope: " + rawScope);
        }
    }

    private String normalizeCategory(String rawCategory) {
        String category = cleanText(rawCategory);
        return category == null ? "OTHER" : category.toUpperCase(Locale.ROOT);
    }

    private String cleanText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private List<Ticket> sortTickets(List<Ticket> tickets) {
        return tickets.stream()
                .sorted(Comparator.comparing(Ticket::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    private boolean canManageTicket(Ticket ticket, User admin) {
        if (admin.getRoles().stream().anyMatch(role -> role.getRoleName() == RoleName.DEAN_ADMIN)) {
            return true;
        }
        if (ticket.getScope() == TicketScope.CAMPUS) {
            return false;
        }
        if (ticket.getHostel() != null) {
            return admin.getManagedHostels().stream().anyMatch(hostel -> hostel.getId().equals(ticket.getHostel().getId()));
        }
        if (ticket.getDepartment() != null) {
            return admin.getManagedDepartments().stream().anyMatch(department -> department.getId().equals(ticket.getDepartment().getId()));
        }
        return false;
    }
}
