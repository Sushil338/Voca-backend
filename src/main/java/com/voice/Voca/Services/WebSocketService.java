package com.voice.Voca.Services;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.voice.Voca.DTO.NotificationResponse;
import com.voice.Voca.DTO.TicketResponse;
import com.voice.Voca.Models.Notification;
import com.voice.Voca.Models.Ticket;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendNotificationToUser(Long userId, Notification notification) {
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/topic/notifications",
            NotificationResponse.from(notification)
        );
    }

    public void sendTicketUpdate(Long userId, Ticket ticket) {
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/topic/tickets",
            TicketResponse.from(ticket, true)
        );
    }

    public void broadcastTicketUpdate(Ticket ticket) {
        messagingTemplate.convertAndSend("/topic/tickets/broadcast", TicketResponse.from(ticket, true));
    }
}
