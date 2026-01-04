package com.pm.messagingservice.presentation.api;

import com.pm.messagingservice.application.conversation.ConversationApplicationService;
import com.pm.messagingservice.application.conversation.ConversationDTO;
import com.pm.messagingservice.application.conversation.CreateConversationCommand;
import com.pm.messagingservice.infrastructure.external.ParticipantDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Conversation operations
 * Presentation Layer
 */
@RestController
@RequestMapping("/api/v1/messaging/conversations")
@CrossOrigin(origins = "*")
public class ConversationController {

    private static final Logger log = LoggerFactory.getLogger(ConversationController.class);

    private final ConversationApplicationService conversationApplicationService;
    private final ParticipantDirectory participantDirectory;

    public ConversationController(
            ConversationApplicationService conversationApplicationService,
            ParticipantDirectory participantDirectory) {
        this.conversationApplicationService = conversationApplicationService;
        this.participantDirectory = participantDirectory;
    }

    @PostMapping
    public ResponseEntity<?> createConversation(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateConversationCommand command) {
        log.info("POST /api/conversations - User: {}", userId);

        // Validate all participants exist (LOCAL_ONLY: check MongoDB user read-model)
        List<String> allParticipants = new ArrayList<>();
        allParticipants.add(userId); // Creator
        if (command.participantIds() != null) {
            allParticipants.addAll(command.participantIds());
        }

        List<String> invalidUsers = participantDirectory.validateUsers(allParticipants);

        if (!invalidUsers.isEmpty()) {
            log.warn("❌ Invalid participants: {}", invalidUsers);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", "Invalid participants",
                            "message",
                            "One or more users do not exist in messaging service yet. Ensure auth-service webhooks have created them.",
                            "invalidUserIds", invalidUsers));
        }

        command = command.withCreatorId(userId);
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
    public ResponseEntity<?> addParticipant(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String conversationId,
            @PathVariable String participantId) {
        log.info("POST /api/conversations/{}/participants/{} - User: {}", conversationId, participantId, userId);

        // Validate participant exists (LOCAL_ONLY)
        if (!participantDirectory.userExists(participantId)) {
            log.warn("❌ Participant not found: {}", participantId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", "Invalid participant",
                            "message",
                            "User does not exist in messaging service yet. Ensure auth-service webhooks have created them.",
                            "userId", participantId));
        }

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
