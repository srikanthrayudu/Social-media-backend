package com.pm.userservice.config;

import com.pm.userservice.domain.audit.UserAuditLog;
import com.pm.userservice.domain.preferences.UserCategoryWeight;
import com.pm.userservice.domain.preferences.UserPreferenceExtension;
import com.pm.userservice.domain.preferences.UserPreferences;
import com.pm.userservice.domain.profile.StoryHighlight;
import com.pm.userservice.domain.relationships.StoryHiddenFrom;
import com.pm.userservice.domain.relationships.UserBlock;
import com.pm.userservice.domain.relationships.UserRestriction;
import com.pm.userservice.domain.settings.UserNotificationSetting;
import com.pm.userservice.domain.settings.UserSettings;
import com.pm.userservice.domain.user.User;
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
@ImportRuntimeHints(AotConfiguration.UserServiceRuntimeHints.class)
public class AotConfiguration {

    static class UserServiceRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // User domain entities
            registerJpaEntity(hints, User.class);

            // Preferences entities
            registerJpaEntity(hints, UserPreferences.class);
            registerJpaEntity(hints, UserCategoryWeight.class);
            registerJpaEntity(hints, UserPreferenceExtension.class);

            // Profile entities
            registerJpaEntity(hints, StoryHighlight.class);

            // Settings entities
            registerJpaEntity(hints, UserSettings.class);
            registerJpaEntity(hints, UserNotificationSetting.class);

            // Audit entities
            registerJpaEntity(hints, UserAuditLog.class);

            // Relationship entities
            registerJpaEntity(hints, UserBlock.class);
            registerJpaEntity(hints, UserRestriction.class);
            registerJpaEntity(hints, StoryHiddenFrom.class);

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
