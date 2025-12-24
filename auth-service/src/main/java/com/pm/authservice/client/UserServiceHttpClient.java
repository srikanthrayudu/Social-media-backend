package com.pm.authservice.client;

import com.pm.authservice.dto.UserSyncRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

/**
 * Declarative HTTP client for user-service using Spring 7's @HttpExchange.
 * This is the modern replacement for manual RestClient calls.
 */
@HttpExchange("/internal")
public interface UserServiceHttpClient {

    @PostExchange("/sync-user")
    Map<String, Object> syncUser(@RequestBody UserSyncRequest request);

    @GetExchange("/users/{userId}")
    Map<String, Object> getUser(@PathVariable("userId") Long userId);
}
