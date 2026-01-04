package com.pm.socialgraph.config;

import com.example.socialgraphservice.domain.model.RelationshipType;
import com.example.socialgraphservice.domain.model.User;
import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.presentation.dto.MutualConnectionsResponse;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.jspecify.annotations.Nullable;

/**
 * AOT Configuration for domain model metadata precomputation.
 * Registers all domain classes for reflection, enabling faster serialization at runtime.
 */
@Configuration
@ImportRuntimeHints(AotConfiguration.SocialGraphServiceRuntimeHints.class)
public class AotConfiguration {

    static class SocialGraphServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Domain models
            registerDomainClass(hints, User.class);
            registerDomainClass(hints, UserId.class);
            registerDomainClass(hints, RelationshipType.class);

            // DTOs
            registerDomainClass(hints, MutualConnectionsResponse.class);

            // Resource hints
            hints.resources()
                .registerPattern("application*.properties")
                .registerPattern("application*.yml")
                .registerPattern("META-INF/spring/*");
        }

        private void registerDomainClass(RuntimeHints hints, Class<?> domainClass) {
            hints.reflection().registerType(domainClass,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_DECLARED_METHODS,
                MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
        }
    }
}
