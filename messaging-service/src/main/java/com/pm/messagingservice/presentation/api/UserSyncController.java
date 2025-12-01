package com.pm.messagingservice.presentation.api;

import com.pm.messagingservice.application.user.UserSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/internal/users/sync")
public class UserSyncController {

    private static final Logger log = LoggerFactory.getLogger(UserSyncController.class);
    private final UserSyncService userSyncService;

    public UserSyncController(UserSyncService userSyncService) {
        this.userSyncService = userSyncService;
    }

    @PostMapping
    public ResponseEntity<Void> syncUser(@RequestBody Map<String, Object> payload,
                                         @RequestHeader(value = "X-Webhook-Event", required = false) String eventType) {
        log.info("Received user sync webhook: event={}, payload={}", eventType, payload);

        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            String username = (String) payload.get("username");
            String email = (String) payload.get("email");
            String name = (String) payload.get("name");
            String action = (String) payload.get("action");

            userSyncService.syncUser(userId, username, email, name, action);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to process user sync webhook", e);
            return ResponseEntity.badRequest().build();
        }
    }
}

