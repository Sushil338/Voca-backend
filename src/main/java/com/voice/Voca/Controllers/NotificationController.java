package com.voice.Voca.Controllers;

import com.voice.Voca.DTO.NotificationResponse;
import com.voice.Voca.Services.NotificationService;
import com.voice.Voca.Services.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> fetchMyNotifications(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(notificationService.getNotifications(currentUser).stream()
                .map(NotificationResponse::from)
                .toList());
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<String> markAlertRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        notificationService.markAsRead(id, currentUser);
        return ResponseEntity.ok("Notification flag successfully modified to read");
    }
}
