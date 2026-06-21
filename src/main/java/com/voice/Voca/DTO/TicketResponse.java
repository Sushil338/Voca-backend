package com.voice.Voca.DTO;

import com.voice.Voca.Models.Department;
import com.voice.Voca.Models.Hostel;
import com.voice.Voca.Models.Ticket;
import com.voice.Voca.Models.TicketScope;
import com.voice.Voca.Models.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String title;
    private String description;
    private TicketScope scope;
    private String category;
    private String location;
    private String imageUrl;
    private String latestAdminImageUrl;
    private TicketStatus status;
    private Boolean isAnonymous;
    private UserSummaryResponse createdBy;
    private Hostel hostel;
    private Department department;
    private Integer upvoteCount;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;

    public static TicketResponse from(Ticket ticket, boolean includeCreatedBy) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .scope(ticket.getScope())
                .category(ticket.getCategory())
                .location(ticket.getLocation())
                .imageUrl(ticket.getImageUrl())
                .latestAdminImageUrl(ticket.getLatestAdminImageUrl())
                .status(ticket.getStatus())
                .isAnonymous(ticket.getIsAnonymous())
                .createdBy(includeCreatedBy ? UserSummaryResponse.from(ticket.getCreatedBy()) : null)
                .hostel(ticket.getHostel())
                .department(ticket.getDepartment())
                .upvoteCount(ticket.getUpvoteCount())
                .updatedAt(ticket.getUpdatedAt())
                .createdAt(ticket.getCreatedAt())
                .build();
    }
}
