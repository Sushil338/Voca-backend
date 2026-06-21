package com.voice.Voca.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketCreationRequest {
    private String title;
    private String description;
    private String scope;
    private String category;
    private String location;
    private String imageUrl;
    private Boolean isAnonymous;
    private Long hostelId;
    private Long departmentId;
}
