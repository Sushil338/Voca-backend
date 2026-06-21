package com.voice.Voca.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketUpdateRequest{
    private String status;  // ACTIVE, IN_PROGRESS, RESOLVED
    private String message; // The comment or progress details added by the admin
    private String imageUrl;
}
