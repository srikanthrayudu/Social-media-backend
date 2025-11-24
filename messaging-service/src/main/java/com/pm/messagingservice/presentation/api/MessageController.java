package com.pm.messagingservice.presentation.api;

import com.pm.messagingservice.application.message.MessageApplicationService;
import com.pm.messagingservice.application.message.MessageDTO;
import com.pm.messagingservice.application.message.SendMessageCommand;
import com.pm.messagingservice.infrastructure.external.UserServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * REST Controller for Message operations
 * Presentation Layer
 */
@RestController
@RequestMapping("/api/conversations/{conversationId}/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    private static final Logger log = LoggerFactory.getLogger(MessageController.class);

    private final MessageApplicationService messageApplicationService;
    private final UserServiceClient userServiceClient;

    public MessageController(
            MessageApplicationService messageApplicationService,
            UserServiceClient userServiceClient) {
        this.messageApplicationService = messageApplicationService;
        this.userServiceClient = userServiceClient;
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @Valid @RequestBody SendMessageCommand command) {
        log.info("POST /api/conversations/{}/messages - User: {}", conversationId, userId);

        // ✅ NEW: Validate user exists
        if (!userServiceClient.userExists(userId)) {
            log.warn("❌ User not found: {}", userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Invalid user",
                            "message", "User does not exist or is inactive",
                            "userId", userId
                    ));
        }

        command.setConversationId(conversationId);
        command.setSenderId(userId);

        MessageDTO response = messageApplicationService.sendMessage(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<MessageDTO>> getMessages(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        log.info("GET /api/conversations/{}/messages - User: {}, page: {}, size: {}",
                conversationId, userId, page, size);

        Page<MessageDTO> messages = messageApplicationService.getMessages(conversationId, userId, page, size);
        return ResponseEntity.ok(messages);
    }

    @PutMapping("/{messageId}/read")
    public ResponseEntity<MessageDTO> markAsRead(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String messageId) {
        log.info("PUT /api/conversations/{}/messages/{}/read - User: {}", conversationId, messageId, userId);

        MessageDTO response = messageApplicationService.markAsRead(messageId, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{messageId}/react")
    public ResponseEntity<MessageDTO> addReaction(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String messageId,
            @RequestParam String emoji) {
        log.info("POST /api/conversations/{}/messages/{}/react - User: {}, emoji: {}",
                conversationId, messageId, userId, emoji);

        MessageDTO response = messageApplicationService.addReaction(messageId, userId, emoji);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{messageId}/react")
    public ResponseEntity<MessageDTO> removeReaction(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String messageId) {
        log.info("DELETE /api/conversations/{}/messages/{}/react - User: {}", conversationId, messageId, userId);

        MessageDTO response = messageApplicationService.removeReaction(messageId, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String messageId) {
        log.info("DELETE /api/conversations/{}/messages/{} - User: {}", conversationId, messageId, userId);

        messageApplicationService.deleteMessage(messageId, userId);
        return ResponseEntity.noContent().build();
    }
}

