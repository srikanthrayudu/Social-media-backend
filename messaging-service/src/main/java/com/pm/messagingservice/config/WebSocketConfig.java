package com.pm.messagingservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebSocketConfig.class);

    @Value("${messaging.websocket.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Enable a simple in-memory broker for broadcasting messages
        registry.enableSimpleBroker("/topic", "/queue");

        // Define prefix for messages from clients to server
        registry.setApplicationDestinationPrefixes("/app");

        // Define prefix for user-specific destinations
        registry.setUserDestinationPrefix("/user");

        log.info("Message broker configured");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register STOMP endpoint
        registry.addEndpoint("/ws/messages")
                .setAllowedOrigins(allowedOrigins.split(","))
                .withSockJS(); // Fallback option for browsers that don't support WebSocket

        log.info("STOMP endpoints registered with allowed origins: {}", allowedOrigins);
    }
}

