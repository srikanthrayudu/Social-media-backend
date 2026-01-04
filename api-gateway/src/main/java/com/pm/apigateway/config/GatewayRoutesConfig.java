package com.pm.apigateway.config;

import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

/**
 * Gateway routes configuration for Spring Cloud Gateway Server MVC.
 * Defines all service routes - no path stripping needed as backend services
 * now use the same /api/v1/... paths.
 *
 * Route pattern: /api/v1/{service-path} -> forwards directly to backend service
 */
@Configuration
public class GatewayRoutesConfig {

    private final GatewayProperties gatewayProperties;

    public GatewayRoutesConfig(GatewayProperties gatewayProperties) {
        this.gatewayProperties = gatewayProperties;
    }

    // ============================================
    // AUTH SERVICE ROUTES (port 8084)
    // Backend endpoints: /api/v1/auth/**, /api/v1/auth/webauthn/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> authServiceRoute() {
        return route("auth-service")
                .route(path("/api/v1/auth/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().authServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> webAuthnRoute() {
        return route("webauthn")
                .route(path("/api/v1/webauthn/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().authServiceUrl())))
                .build();
    }

    // ============================================
    // USER SERVICE ROUTES (port 8081)
    // Backend endpoints: /api/v1/users/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> userServiceRoute() {
        return route("user-service")
                .route(path("/api/v1/users/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().userServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> accountsRoute() {
        return route("accounts")
                .route(path("/api/v1/accounts/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().userServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> profilesRoute() {
        return route("profiles")
                .route(path("/api/v1/profiles/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().userServiceUrl())))
                .build();
    }

    // ============================================
    // MEDIA SERVICE ROUTES (port 8082)
    // Backend endpoints: /api/v1/media/posts/**, /api/v1/media/reels/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> mediaPostsRoute() {
        return route("media-posts")
                .route(path("/api/v1/media/posts/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().mediaServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> mediaReelsRoute() {
        return route("media-reels")
                .route(path("/api/v1/media/reels/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().mediaServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> mediaServiceRoute() {
        return route("media-service")
                .route(path("/api/v1/media/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().mediaServiceUrl())))
                .build();
    }

    // ============================================
    // FEED SERVICE ROUTES (port 8083)
    // Backend endpoints: /api/v1/feed/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> feedServiceRoute() {
        return route("feed-service")
                .route(path("/api/v1/feed/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().feedServiceUrl())))
                .build();
    }

    // ============================================
    // MESSAGING SERVICE ROUTES (port 8087)
    // Backend endpoints: /api/v1/messaging/conversations/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> conversationsRoute() {
        return route("conversations")
                .route(path("/api/v1/conversations/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().messagingServiceUrl())))
                .build();
    }

    // ============================================
    // SOCIAL GRAPH SERVICE ROUTES (port 8086)
    // Backend endpoints: /api/v1/social-graph/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> socialGraphServiceRoute() {
        return route("social-graph-service")
                .route(path("/api/v1/social-graph/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().socialGraphServiceUrl())))
                .build();
    }

    // ============================================
    // COMMENT SERVICE ROUTES (port 8085)
    // Backend endpoints: /api/v1/comments/**, /api/v1/posts/{postId}/comments/**
    // ============================================

    @Bean
    public RouterFunction<ServerResponse> commentServiceRoute() {
        return route("comment-service")
                .route(path("/api/v1/comments/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().commentServiceUrl())))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> postCommentsRoute() {
        return route("post-comments")
                .route(path("/api/v1/posts/*/comments/**"), HandlerFunctions.http())
                .before(uri(URI.create(gatewayProperties.services().commentServiceUrl())))
                .build();
    }
}
