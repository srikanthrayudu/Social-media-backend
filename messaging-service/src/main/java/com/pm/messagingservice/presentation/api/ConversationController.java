package com.pm.messagingservice.presentation.api;

import com.pm.messagingservice.application.conversation.ConversationApplicationService;
import com.pm.messagingservice.application.conversation.ConversationDTO;
import com.pm.messagingservice.application.conversation.CreateConversationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Conversation operations
 * Presentation Layer
 */
@RestController
@RequestMapping("/api/conversations")
@CrossOrigin(origins = "*")
public class ConversationController {

    private static final Logger log = LoggerFactory.getLogger(ConversationController.class);

    private final ConversationApplicationService conversationApplicationService;

    public ConversationController(ConversationApplicationService conversationApplicationService) {
        this.conversationApplicationService = conversationApplicationService;
    }

    @PostMapping
    public ResponseEntity<ConversationDTO> createConversation(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateConversationCommand command) {
        log.info("POST /api/conversations - User: {}", userId);

        command.setCreatorId(userId);
        ConversationDTO response = conversationApplicationService.createConversation(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ConversationDTO>> getUserConversations(
            @RequestHeader("X-User-Id") String userId) {
        log.info("GET /api/conversations - User: {}", userId);

        List<ConversationDTO> conversations = conversationApplicationService.getUserConversations(userId);
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationDTO> getConversation(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId) {
        log.info("GET /api/conversations/{} - User: {}", conversationId, userId);

        ConversationDTO conversation = conversationApplicationService.getConversation(conversationId, userId);
        return ResponseEntity.ok(conversation);
    }

    @PostMapping("/{conversationId}/participants/{participantId}")
    public ResponseEntity<Void> addParticipant(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String participantId) {
        log.info("POST /api/conversations/{}/participants/{} - User: {}", conversationId, participantId, userId);

        conversationApplicationService.addParticipant(conversationId, userId, participantId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{conversationId}/participants/{participantId}")
    public ResponseEntity<Void> removeParticipant(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String participantId) {
        log.info("DELETE /api/conversations/{}/participants/{} - User: {}", conversationId, participantId, userId);

        conversationApplicationService.removeParticipant(conversationId, userId, participantId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId) {
        log.info("DELETE /api/conversations/{} - User: {}", conversationId, userId);

        conversationApplicationService.deleteConversation(conversationId, userId);
        return ResponseEntity.noContent().build();
    }
}

