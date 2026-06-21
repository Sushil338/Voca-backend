package com.voice.Voca.Services;

import com.voice.Voca.Models.Notification;
import com.voice.Voca.Models.User;
import com.voice.Voca.Repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public void createNotification(User recipient, String message) {
        Notification notification = Notification.builder()
                .user(recipient)
                .message(message)
                .createdAt(LocalDateTime.now())
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        // Notify user via WebSocket
        webSocketService.sendNotificationToUser(recipient.getId(), savedNotification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotifications(UserPrincipal currentUser) {
        List<Notification> notifications = new ArrayList<>();
        notifications.addAll(notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(currentUser.getId()));
        notifications.addAll(notificationRepository.findTop10ByUserIdAndIsReadTrueOrderByCreatedAtDesc(currentUser.getId()));
        notifications.sort(Comparator.comparing(Notification::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return notifications;
    }

    @Transactional
    public void markAsRead(Long notificationId, UserPrincipal currentUser) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification data entity not found"));

        // Structural validation to avoid multi-tenant context updates
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access Denied: Notification ownership verification failed");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
}
