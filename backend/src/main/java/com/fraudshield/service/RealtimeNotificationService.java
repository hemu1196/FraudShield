package com.fraudshield.service;

import com.fraudshield.dto.AlertDtos.AlertResponse;
import com.fraudshield.dto.TransactionDtos.TransactionResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealtimeNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimeNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastTransaction(TransactionResponse tx) {
        try {
            messagingTemplate.convertAndSend("/topic/transactions", tx);
        } catch (Exception ignored) {}
    }

    public void broadcastAlert(AlertResponse alert) {
        try {
            messagingTemplate.convertAndSend("/topic/alerts", alert);
        } catch (Exception ignored) {}
    }
}
