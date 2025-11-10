package com.pm.messagingservice.presentation.websocket;

import com.pm.messagingservice.infrastructure.messaging.WebSocketNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/**
 * WebSocket Controller for real-time messaging
 * Presentation Layer
 */
@Controller
public class WebSocketController {

    private static final Logger log = LoggerFactory.getLogger(WebSocketController.class);

    private final WebSocketNotificationService webSocketNotificationService;

    public WebSocketController(WebSocketNotificationService webSocketNotificationService) {
        this.webSocketNotificationService = webSocketNotificationService;
    }

    @MessageMapping("/conversations/{conversationId}/typing")
    public void handleTypingIndicator(
            @DestinationVariable String conversationId,
            @Payload TypingIndicatorMessage message,
            Principal principal) {
        log.debug("Typing indicator for conversation {}: user={}, isTyping={}",
                conversationId, message.userId(), message.isTyping());
        webSocketNotificationService.notifyTypingIndicator(conversationId, message.userId(), message.isTyping());
    }

    @MessageMapping("/users/status")
    public void handleUserStatus(@Payload UserStatusMessage message, Principal principal) {
        log.info("User status update: user={}, isOnline={}", message.userId(), message.isOnline());
        webSocketNotificationService.notifyUserStatus(message.userId(), message.isOnline());
    }

    @SubscribeMapping("/conversations/{conversationId}/messages")
    public void subscribeToConversation(@DestinationVariable String conversationId, Principal principal) {
        log.info("User subscribed to conversation: {}", conversationId);
    }

    @SubscribeMapping("/users/{userId}/status")
    public void subscribeToUserStatus(@DestinationVariable String userId, Principal principal) {
        log.info("Subscribed to user status: {}", userId);
    }

    public record TypingIndicatorMessage(String userId, boolean isTyping) {}
    public record UserStatusMessage(String userId, boolean isOnline) {}
}

