package com.pm.commentservice.config;

import com.example.commentservice.application.dto.CommentResponse;
import com.example.commentservice.application.dto.CommentThreadResponse;
import com.example.commentservice.application.dto.CreateCommentRequest;
import com.example.commentservice.application.dto.CreateReplyRequest;
import com.example.commentservice.application.dto.UpdateCommentRequest;
import com.example.commentservice.domain.aggregate.Comment;
import com.example.commentservice.domain.valueobject.CommentId;
import com.example.commentservice.domain.valueobject.CommentStatus;
import com.example.commentservice.domain.valueobject.Content;
import com.example.commentservice.domain.valueobject.PostId;
import com.example.commentservice.domain.valueobject.Timestamp;
import com.example.commentservice.domain.valueobject.UserId;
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
@ImportRuntimeHints(AotConfiguration.CommentServiceRuntimeHints.class)
public class AotConfiguration {

    static class CommentServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Domain aggregates
            registerDomainClass(hints, Comment.class);

            // Value objects
            registerDomainClass(hints, CommentId.class);
            registerDomainClass(hints, CommentStatus.class);
            registerDomainClass(hints, Content.class);
            registerDomainClass(hints, PostId.class);
            registerDomainClass(hints, Timestamp.class);
            registerDomainClass(hints, UserId.class);

            // DTOs
            registerDomainClass(hints, CommentResponse.class);
            registerDomainClass(hints, CommentThreadResponse.class);
            registerDomainClass(hints, CreateCommentRequest.class);
            registerDomainClass(hints, CreateReplyRequest.class);
            registerDomainClass(hints, UpdateCommentRequest.class);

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
