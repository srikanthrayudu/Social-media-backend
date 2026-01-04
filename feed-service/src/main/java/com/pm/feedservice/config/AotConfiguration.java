package com.pm.feedservice.config;

import com.pm.feedservice.application.dto.*;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.jspecify.annotations.Nullable;

/**
 * AOT Configuration for DTO metadata precomputation.
 * Registers all DTOs for reflection, enabling faster Jackson serialization at runtime.
 */
@Configuration
@ImportRuntimeHints(AotConfiguration.FeedServiceRuntimeHints.class)
public class AotConfiguration {

    static class FeedServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Feed DTOs
            registerDomainClass(hints, ReelDto.class);
            registerDomainClass(hints, ReelMetadataDto.class);
            registerDomainClass(hints, ReelStaticMetadata.class);
            registerDomainClass(hints, ReelInteractionMetadata.class);
            registerDomainClass(hints, UserMetadataDto.class);
            registerDomainClass(hints, InteractionRequest.class);
            registerDomainClass(hints, CategoryBatchRequest.class);
            registerDomainClass(hints, CategoryBatchResponse.class);
            registerDomainClass(hints, CategoryWeightsUpdateRequest.class);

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
