package com.pm.messagingservice.config;

import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.message.Message;
import com.pm.messagingservice.domain.user.User;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.jspecify.annotations.Nullable;

/**
 * AOT Configuration for MongoDB document metadata precomputation.
 * Registers all MongoDB document classes for reflection, enabling Spring Data to precompute:
 * - Document metadata
 * - Field mappings
 * - Index definitions
 */
@Configuration
@ImportRuntimeHints(AotConfiguration.MessagingServiceRuntimeHints.class)
public class AotConfiguration {

    static class MessagingServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Messaging domain documents
            registerMongoDocument(hints, Conversation.class);
            registerMongoDocument(hints, Message.class);
            registerMongoDocument(hints, User.class);

            // Resource hints
            hints.resources()
                .registerPattern("application*.properties")
                .registerPattern("application*.yml")
                .registerPattern("META-INF/spring/*");
        }

        private void registerMongoDocument(RuntimeHints hints, Class<?> documentClass) {
            hints.reflection().registerType(documentClass,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_DECLARED_METHODS,
                MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
        }
    }
}
