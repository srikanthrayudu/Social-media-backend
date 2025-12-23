package com.example.socialgraphservice.infrastructure.config;

import com.example.socialgraphservice.application.usecase.*;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.repository.UserRepository;
import com.example.socialgraphservice.domain.service.MutualConnectionsService;
import com.example.socialgraphservice.infrastructure.integration.client.FeedServiceClient;
import com.example.socialgraphservice.infrastructure.persistence.InMemorySocialGraphRepository;
import com.example.socialgraphservice.infrastructure.persistence.InMemoryUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Configuration for Dependency Injection
 *
 * INFRASTRUCTURE LAYER RESPONSIBILITY:
 * - Wire dependencies using Spring
 * - Create infrastructure implementations
 * - Inject into application and domain services
 *
 * DDD PRINCIPLE:
 * Domain and application layers don't know about Spring.
 * Only this configuration class couples to the framework.
 *
 * FUTURE MIGRATION:
 * To replace in-memory implementation with JanusGraph:
 * 1. Create JanusGraphUserRepository implements UserRepository
 * 2. Create JanusGraphSocialGraphRepository implements SocialGraphRepository
 * 3. Change @Bean methods to return new implementations
 * 4. No changes needed in domain, application, or presentation layers!
 */
@Configuration
public class SocialGraphConfiguration {

    /**
     * In-memory User Repository Bean
     *
     * MIGRATION NOTE:
     * Replace with: return new JanusGraphUserRepository(janusGraphClient);
     */
    @Bean
    public UserRepository userRepository() {
        return new InMemoryUserRepository();
    }

    /**
     * In-memory Social Graph Repository Bean
     *
     * MIGRATION NOTE:
     * Replace with: return new JanusGraphSocialGraphRepository(janusGraphClient);
     */
    @Bean
    public SocialGraphRepository socialGraphRepository() {
        return new InMemorySocialGraphRepository();
    }

    /**
     * Domain Service: Mutual Connections Service
     *
     * NOTE: This bean remains unchanged during migration.
     * It depends on the SocialGraphRepository abstraction.
     */
    @Bean
    public MutualConnectionsService mutualConnectionsService(
            SocialGraphRepository socialGraphRepository) {
        return new MutualConnectionsService(socialGraphRepository);
    }

    /**
     * Use Case: Follow User (with Feed Service integration)
     */
    @Bean
    public FollowUserUseCase followUserUseCase(
            UserRepository userRepository,
            SocialGraphRepository socialGraphRepository,
            @Autowired(required = false) FeedServiceClient feedServiceClient) {
        return new FollowUserUseCase(userRepository, socialGraphRepository, feedServiceClient);
    }

    /**
     * Use Case: Unfollow User (with Feed Service integration)
     */
    @Bean
    public UnfollowUserUseCase unfollowUserUseCase(
            UserRepository userRepository,
            SocialGraphRepository socialGraphRepository,
            @Autowired(required = false) FeedServiceClient feedServiceClient) {
        return new UnfollowUserUseCase(userRepository, socialGraphRepository, feedServiceClient);
    }

    /**
     * Use Case: Block User
     */
    @Bean
    public BlockUserUseCase blockUserUseCase(
            UserRepository userRepository,
            SocialGraphRepository socialGraphRepository) {
        return new BlockUserUseCase(userRepository, socialGraphRepository);
    }

    /**
     * Use Case: Get User Connections
     */
    @Bean
    public GetUserConnectionsUseCase getUserConnectionsUseCase(
            SocialGraphRepository socialGraphRepository,
            MutualConnectionsService mutualConnectionsService) {
        return new GetUserConnectionsUseCase(socialGraphRepository, mutualConnectionsService);
    }

    /**
     * Use Case: Get Mutual Connections
     */
    @Bean
    public GetMutualConnectionsUseCase getMutualConnectionsUseCase(
            MutualConnectionsService mutualConnectionsService) {
        return new GetMutualConnectionsUseCase(mutualConnectionsService);
    }
}

