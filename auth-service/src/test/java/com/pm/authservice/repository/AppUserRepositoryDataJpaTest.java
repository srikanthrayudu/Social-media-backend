package com.pm.authservice.repository;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests using @SpringBootTest.
 *
 * Note: In Spring Boot 4.x, @DataJpaTest slice has been reorganized.
 * Using @SpringBootTest with @Transactional provides similar behavior
 * with automatic rollback after each test.
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 * - Uses @Testcontainers for container lifecycle management
 * - Uses @Transactional for test isolation (auto-rollback)
 */
@Tag("repository")
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Transactional
@DisplayName("AppUserRepository Tests")
class AppUserRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb_test")
        .withUsername("test")
        .withPassword("test");

    private final AppUserRepository appUserRepository;
    private final AuthUserRepository authUserRepository;

    private AuthUser savedAuthUser;

    AppUserRepositoryDataJpaTest(AppUserRepository appUserRepository, AuthUserRepository authUserRepository) {
        this.appUserRepository = appUserRepository;
        this.authUserRepository = authUserRepository;
    }

    @BeforeEach
    void setUp() {
        appUserRepository.deleteAll();
        // Create a base AuthUser for AppUser associations
        AuthUser authUser = new AuthUser();
        savedAuthUser = authUserRepository.save(authUser);
    }

    @Nested
    @DisplayName("findByUsername")
    class FindByUsername {

        @Test
        @DisplayName("Should find user by username")
        void shouldFindUserByUsername() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("john_doe");
            user.setEmail("john@example.com");
            user.setPasswordHash("hashed_password");
            user.setAuthUser(savedAuthUser);
            appUserRepository.save(user);

            // When
            Optional<AppUser> found = appUserRepository.findByUsername("john_doe");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getUsername()).isEqualTo("john_doe");
            assertThat(found.get().getEmail()).isEqualTo("john@example.com");
        }

        @Test
        @DisplayName("Should return empty when username not found")
        void shouldReturnEmptyWhenUsernameNotFound() {
            // When
            Optional<AppUser> found = appUserRepository.findByUsername("nonexistent");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Should be case-sensitive for username lookup")
        void shouldBeCaseSensitive() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("JohnDoe");
            user.setEmail("john@example.com");
            user.setPasswordHash("hashed_password");
            user.setAuthUser(savedAuthUser);
            appUserRepository.save(user);

            // When
            Optional<AppUser> foundLower = appUserRepository.findByUsername("johndoe");
            Optional<AppUser> foundExact = appUserRepository.findByUsername("JohnDoe");

            // Then
            assertThat(foundLower).isEmpty();
            assertThat(foundExact).isPresent();
        }
    }

    @Nested
    @DisplayName("findByEmail")
    class FindByEmail {

        @Test
        @DisplayName("Should find user by email")
        void shouldFindUserByEmail() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("jane_doe");
            user.setEmail("jane@example.com");
            user.setPasswordHash("hashed_password");
            user.setAuthUser(savedAuthUser);
            appUserRepository.save(user);

            // When
            Optional<AppUser> found = appUserRepository.findByEmail("jane@example.com");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getEmail()).isEqualTo("jane@example.com");
        }

        @Test
        @DisplayName("Should return empty when email not found")
        void shouldReturnEmptyWhenEmailNotFound() {
            // When
            Optional<AppUser> found = appUserRepository.findByEmail("notfound@example.com");

            // Then
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByAuthUserId")
    class FindByAuthUserId {

        @Test
        @DisplayName("Should find user by auth user ID")
        void shouldFindUserByAuthUserId() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("linked_user");
            user.setEmail("linked@example.com");
            user.setPasswordHash("hashed_password");
            user.setAuthUser(savedAuthUser);
            appUserRepository.save(user);

            // When
            Optional<AppUser> found = appUserRepository.findByAuthUserId(savedAuthUser.getId());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getAuthUser().getId()).isEqualTo(savedAuthUser.getId());
        }

        @Test
        @DisplayName("Should return empty when auth user ID not found")
        void shouldReturnEmptyWhenAuthUserIdNotFound() {
            // When
            Optional<AppUser> found = appUserRepository.findByAuthUserId(99999L);

            // Then
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("CRUD operations")
    class CrudOperations {

        @Test
        @DisplayName("Should save and retrieve user")
        void shouldSaveAndRetrieveUser() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("new_user");
            user.setEmail("new@example.com");
            user.setPasswordHash("hashed_password");
            user.setEnabled(true);
            user.setAuthUser(savedAuthUser);

            // When
            AppUser saved = appUserRepository.save(user);
            Optional<AppUser> retrieved = appUserRepository.findById(saved.getId());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getUsername()).isEqualTo("new_user");
            assertThat(retrieved.get().isEnabled()).isTrue();
        }

        @Test
        @DisplayName("Should update user")
        void shouldUpdateUser() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("update_test");
            user.setEmail("update@example.com");
            user.setPasswordHash("original_hash");
            user.setAuthUser(savedAuthUser);
            AppUser saved = appUserRepository.save(user);

            // When
            saved.setPasswordHash("updated_hash");
            appUserRepository.saveAndFlush(saved);

            // Then
            Optional<AppUser> updated = appUserRepository.findById(saved.getId());
            assertThat(updated).isPresent();
            assertThat(updated.get().getPasswordHash()).isEqualTo("updated_hash");
        }

        @Test
        @DisplayName("Should delete user")
        void shouldDeleteUser() {
            // Given
            AppUser user = new AppUser();
            user.setUsername("delete_test");
            user.setEmail("delete@example.com");
            user.setPasswordHash("hashed_password");
            user.setAuthUser(savedAuthUser);
            AppUser saved = appUserRepository.save(user);
            Long id = saved.getId();

            // When
            appUserRepository.deleteById(id);
            appUserRepository.flush();

            // Then
            Optional<AppUser> deleted = appUserRepository.findById(id);
            assertThat(deleted).isEmpty();
        }
    }
}

