package com.pm.authservice.config;

import com.pm.authservice.model.*;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.jspecify.annotations.Nullable;

/**
 * AOT Configuration for Hibernate/JPA entity metadata precomputation.
 * Registers all JPA entities for reflection, enabling Hibernate to precompute:
 * - Entity metadata
 * - Table and column mappings
 * - Association mappings (OneToMany, ManyToOne, etc.)
 * - Index and constraint definitions
 */
@Configuration
@ImportRuntimeHints(AotConfiguration.AuthServiceRuntimeHints.class)
public class AotConfiguration {

    static class AuthServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Auth domain entities - full reflection for Hibernate metadata
            registerJpaEntity(hints, AuthUser.class);
            registerJpaEntity(hints, AppUser.class);
            registerJpaEntity(hints, UserSession.class);
            registerJpaEntity(hints, PasskeyCredential.class);
            registerJpaEntity(hints, PasswordHistory.class);
            registerJpaEntity(hints, LoginAttempt.class);
            registerJpaEntity(hints, EmailVerificationToken.class);

            // Hibernate internal classes for proxy support
            hints.reflection()
                .registerType(org.hibernate.proxy.HibernateProxy.class, MemberCategory.values())
                .registerType(org.hibernate.collection.spi.PersistentCollection.class, MemberCategory.values());

            // Resource hints
            hints.resources()
                .registerPattern("application*.properties")
                .registerPattern("application*.yml")
                .registerPattern("META-INF/spring/*")
                .registerPattern("META-INF/persistence.xml")
                .registerPattern("META-INF/orm.xml");
        }

        private void registerJpaEntity(RuntimeHints hints, Class<?> entityClass) {
            hints.reflection().registerType(entityClass,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_DECLARED_METHODS,
                MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
        }
    }
}
