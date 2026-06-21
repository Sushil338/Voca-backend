package com.voice.Voca.Controllers;

import com.voice.Voca.DTO.UserProfileResponse;
import com.voice.Voca.Services.DeanService;
import com.voice.Voca.Services.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dean")
@RequiredArgsConstructor
public class DeanController {

    private final DeanService deanService;

    @PostMapping("/tickets/{ticketId}/reveal")
    @PreAuthorize("hasRole('DEAN_ADMIN')")
    public ResponseEntity<UserProfileResponse> auditBreakAnonymity(
            @PathVariable Long ticketId,
            @RequestBody Map<String, String> requestPayload,
            @AuthenticationPrincipal UserPrincipal deanPrincipal) {

        String reason = requestPayload.get("reason");
        return ResponseEntity.ok(UserProfileResponse.from(deanService.revealAnonymityIdentity(ticketId, reason, deanPrincipal)));
    }
}
