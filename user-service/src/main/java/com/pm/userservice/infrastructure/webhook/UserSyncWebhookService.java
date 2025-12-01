package com.pm.userservice.infrastructure.webhook;

import com.pm.userservice.domain.user.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserSyncWebhookService {

    private final WebhookService webhookService;

    public UserSyncWebhookService(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    public void sendUserCreatedEvent(User user) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getId());
        payload.put("username", user.getUsername());
        payload.put("email", user.getEmail());
        payload.put("name", user.getName());
        payload.put("avatarUrl", user.getAvatarUrl());
        payload.put("action", "CREATE");

        WebhookEvent event = new WebhookEvent(
            WebhookEventType.USER_CREATED.getValue(),
            user.getId(),
            payload
        );

        webhookService.sendToMessagingService(event);
    }

    public void sendUserUpdatedEvent(User user) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getId());
        payload.put("username", user.getUsername());
        payload.put("email", user.getEmail());
        payload.put("name", user.getName());
        payload.put("avatarUrl", user.getAvatarUrl());
        payload.put("action", "UPDATE");

        WebhookEvent event = new WebhookEvent(
            WebhookEventType.USER_PROFILE_UPDATED.getValue(),
            user.getId(),
            payload
        );

        webhookService.sendToMessagingService(event);
        webhookService.sendToFeedService(event);
    }
}

