package com.pm.messagingservice.infrastructure.messaging;

import com.pm.messagingservice.domain.message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Service for WebSocket notifications
 * Infrastructure Layer
 */
@Service
public class WebSocketNotificationService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyNewMessage(String conversationId, Message message) {
        log.debug("Broadcasting new message {} to conversation {}", message.getId(), conversationId);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/messages", message);
    }

    public void notifyMessageUpdate(String conversationId, Message message) {
        log.debug("Broadcasting message update {} to conversation {}", message.getId(), conversationId);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/updates", message);
    }

    public void notifyTypingIndicator(String conversationId, String userId, boolean isTyping) {
        log.debug("Broadcasting typing indicator for user {} in conversation {}: {}", userId, conversationId, isTyping);
        TypingIndicator indicator = new TypingIndicator(userId, isTyping);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/typing", indicator);
    }

    public void notifyUserStatus(String userId, boolean isOnline) {
        log.info("Broadcasting user status for {}: {}", userId, isOnline ? "online" : "offline");
        UserStatus status = new UserStatus(userId, isOnline);
        messagingTemplate.convertAndSend("/topic/users/" + userId + "/status", status);
    }

    public record TypingIndicator(String userId, boolean isTyping) {}
    public record UserStatus(String userId, boolean isOnline) {}
}

