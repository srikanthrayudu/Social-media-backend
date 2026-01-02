package com.pm.authservice.service;

import com.pm.authservice.config.AuthProperties;
import com.pm.authservice.config.ServicesProperties;
import com.pm.authservice.domain.AuthenticationResult;
import com.pm.authservice.domain.FailureReason;
import com.pm.authservice.exception.InvalidCredentialsException;
import com.pm.authservice.exception.UserAlreadyExistsException;
import com.pm.authservice.infrastructure.webhook.AuthEventWebhookService;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import com.pm.authservice.repository.PasswordHistoryRepository;
import com.pm.authservice.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService using Mockito.
 *
 * Benefits:
 * - Fast execution (no Spring context)
 * - Isolated testing of business logic
 * - Fine-grained control over dependencies
 *
 * Spring Boot 4.x / Java 25 compliant:
 * - Uses @ExtendWith(MockitoExtension.class)
 * - Uses BDDMockito for readable given/when/then style
 * - Tests both success and failure scenarios
 */
@Tag("unit")
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AuthService Unit Tests")
class AuthServiceUnitTest {

    @Mock
    private AppUserRepository userRepo;

    @Mock
    private AuthUserRepository authUserRepo;

    @Mock
    private PasswordHistoryRepository passwordHistoryRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private EmailVerificationService emailVerificationService;

    @Mock
    private PasswordValidationService passwordValidationService;

    @Mock
    private AccountSecurityService accountSecurityService;

    @Mock
    private SessionManagementService sessionManagementService;

    @Mock
    private AuthEventWebhookService authEventWebhookService;

    @Mock
    private AuthProperties authProperties;

    @Mock
    private ServicesProperties servicesProperties;

    @Mock
    private AuthProperties.AccountConfig accountConfig;

    @Mock
    private ServicesProperties.UserServiceConfig userServiceConfig;

    @Mock
    private AuthProperties.EmailVerificationConfig emailVerificationConfig;

    @Captor
    private ArgumentCaptor<AppUser> userCaptor;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepo,
            authUserRepo,
            passwordHistoryRepo,
            passwordEncoder,
            jwtUtil,
            emailVerificationService,
            passwordValidationService,
            accountSecurityService,
            sessionManagementService,
            authEventWebhookService,
            authProperties,
            servicesProperties
        );
    }

    @Nested
    @DisplayName("register()")
    class Register {

        @BeforeEach
        void setUpRegistration() {
            given(authProperties.account()).willReturn(accountConfig);
            given(accountConfig.passwordExpiryDays()).willReturn(90);
            given(servicesProperties.userService()).willReturn(userServiceConfig);
            given(userServiceConfig.syncEnabled()).willReturn(false);
        }

        @Test
        @DisplayName("Should register new user successfully")
        void shouldRegisterNewUser() {
            // Given
            String username = "newuser";
            String password = "Password@123";
            String email = "newuser@example.com";

            AuthUser authUser = new AuthUser();
            authUser.setId(1L);

            given(userRepo.findByEmail(email.toLowerCase())).willReturn(Optional.empty());
            given(userRepo.findByUsername(username)).willReturn(Optional.empty());
            given(passwordValidationService.validate(password))
                .willReturn(new PasswordValidationService.PasswordValidationResult(true, Collections.emptyList()));
            given(authUserRepo.save(any(AuthUser.class))).willReturn(authUser);
            given(passwordEncoder.encode(password)).willReturn("encoded_password");
            given(userRepo.save(any(AppUser.class))).willAnswer(inv -> {
                AppUser u = inv.getArgument(0);
                u.setId(1L);
                return u;
            });

            // When
            AppUser result = authService.register(username, password, email);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo(username);
            assertThat(result.getEmail()).isEqualTo(email.toLowerCase());

            verify(userRepo).save(userCaptor.capture());
            AppUser savedUser = userCaptor.getValue();
            assertThat(savedUser.getPasswordHash()).isEqualTo("encoded_password");
            assertThat(savedUser.isEnabled()).isTrue();

            verify(emailVerificationService).createAndSend(eq(authUser), eq(email.toLowerCase()));
        }

        @Test
        @DisplayName("Should throw exception for duplicate email")
        void shouldThrowExceptionForDuplicateEmail() {
            // Given
            String email = "existing@example.com";
            given(userRepo.findByEmail(email.toLowerCase())).willReturn(Optional.of(new AppUser()));

            // When & Then
            assertThatThrownBy(() -> authService.register("newuser", "Password@123", email))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessage("user already exists");

            verify(userRepo, never()).save(any());
        }

        @Test
        @DisplayName("Should reject weak password")
        void shouldRejectWeakPassword() {
            // Given
            String email = "user@example.com";
            String weakPassword = "123";

            given(userRepo.findByEmail(email.toLowerCase())).willReturn(Optional.empty());
            given(passwordValidationService.validate(weakPassword))
                .willReturn(new PasswordValidationService.PasswordValidationResult(
                    false, List.of("Password is too weak")));

            // When & Then
            assertThatThrownBy(() -> authService.register("user", weakPassword, email))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Password validation failed");

            verify(userRepo, never()).save(any());
        }

        @Test
        @DisplayName("Should derive username from email when not provided")
        void shouldDeriveUsernameFromEmail() {
            // Given
            String email = "john.doe@example.com";
            AuthUser authUser = new AuthUser();
            authUser.setId(1L);

            given(userRepo.findByEmail(email.toLowerCase())).willReturn(Optional.empty());
            given(userRepo.findByUsername(anyString())).willReturn(Optional.empty());
            given(passwordValidationService.validate(any()))
                .willReturn(new PasswordValidationService.PasswordValidationResult(true, Collections.emptyList()));
            given(authUserRepo.save(any(AuthUser.class))).willReturn(authUser);
            given(passwordEncoder.encode(any())).willReturn("encoded");
            given(userRepo.save(any(AppUser.class))).willAnswer(inv -> {
                AppUser u = inv.getArgument(0);
                u.setId(1L);
                return u;
            });

            // When
            AppUser result = authService.register(null, "Password@123", email);

            // Then
            verify(userRepo).save(userCaptor.capture());
            // Username should be derived from email prefix
            assertThat(userCaptor.getValue().getUsername()).isNotNull();
        }
    }

    @Nested
    @DisplayName("loginWithResult()")
    class LoginWithResult {

        @Test
        @DisplayName("Should return success for valid credentials")
        void shouldReturnSuccessForValidCredentials() {
            // Given
            String username = "testuser";
            String password = "Password@123";
            String ipAddress = "127.0.0.1";
            String userAgent = "Test Agent";

            AuthUser authUser = new AuthUser();
            authUser.setId(1L);

            AppUser user = new AppUser();
            user.setId(1L);
            user.setUsername(username);
            user.setPasswordHash("encoded_password");
            user.setEnabled(true);
            user.setEmailVerified(true);
            user.setAuthUser(authUser);

            given(accountSecurityService.isAccountLocked(username)).willReturn(false);
            given(userRepo.findByUsername(username)).willReturn(Optional.of(user));
            given(passwordEncoder.matches(password, "encoded_password")).willReturn(true);
            given(jwtUtil.generateToken(eq(username), eq(authUser.getId()))).willReturn("jwt-token");
            given(authProperties.emailVerification()).willReturn(emailVerificationConfig);
            given(emailVerificationConfig.enforceLogin()).willReturn(false);

            // When
            AuthenticationResult result = authService.loginWithResult(username, password, ipAddress, userAgent);

            // Then
            assertThat(result).isInstanceOf(AuthenticationResult.Success.class);
            var success = (AuthenticationResult.Success) result;
            assertThat(success.token()).isEqualTo("jwt-token");
            assertThat(success.username()).isEqualTo(username);
        }

        @Test
        @DisplayName("Should return AccountLocked for locked account")
        void shouldReturnAccountLockedForLockedAccount() {
            // Given
            String username = "lockeduser";
            given(accountSecurityService.isAccountLocked(username)).willReturn(true);
            given(accountSecurityService.getLockoutRemainingSeconds(username)).willReturn(300L);

            // When
            AuthenticationResult result = authService.loginWithResult(username, "password", null, null);

            // Then
            assertThat(result).isInstanceOf(AuthenticationResult.AccountLocked.class);
            var locked = (AuthenticationResult.AccountLocked) result;
            assertThat(locked.remainingSeconds()).isEqualTo(300L);
        }

        @Test
        @DisplayName("Should return failure for invalid credentials")
        void shouldReturnFailureForInvalidCredentials() {
            // Given
            String username = "testuser";
            AppUser user = new AppUser();
            user.setUsername(username);
            user.setPasswordHash("encoded_password");
            user.setEnabled(true);

            given(accountSecurityService.isAccountLocked(username)).willReturn(false);
            given(userRepo.findByUsername(username)).willReturn(Optional.of(user));
            given(passwordEncoder.matches(anyString(), eq("encoded_password"))).willReturn(false);

            // When
            AuthenticationResult result = authService.loginWithResult(username, "wrong_password", null, null);

            // Then
            assertThat(result).isInstanceOf(AuthenticationResult.Failure.class);
            var failure = (AuthenticationResult.Failure) result;
            assertThat(failure.reason()).isEqualTo(FailureReason.INVALID_PASSWORD);
        }

        @Test
        @DisplayName("Should return failure for user not found")
        void shouldReturnFailureForUserNotFound() {
            // Given
            String username = "nonexistent";
            given(accountSecurityService.isAccountLocked(username)).willReturn(false);
            given(userRepo.findByUsername(username)).willReturn(Optional.empty());

            // When
            AuthenticationResult result = authService.loginWithResult(username, "password", null, null);

            // Then
            assertThat(result).isInstanceOf(AuthenticationResult.Failure.class);
            var failure = (AuthenticationResult.Failure) result;
            assertThat(failure.reason()).isEqualTo(FailureReason.USER_NOT_FOUND);
        }

        @Test
        @DisplayName("Should return failure for disabled account")
        void shouldReturnFailureForDisabledAccount() {
            // Given
            String username = "disableduser";
            AppUser user = new AppUser();
            user.setUsername(username);
            user.setEnabled(false);

            given(accountSecurityService.isAccountLocked(username)).willReturn(false);
            given(userRepo.findByUsername(username)).willReturn(Optional.of(user));

            // When
            AuthenticationResult result = authService.loginWithResult(username, "password", null, null);

            // Then
            assertThat(result).isInstanceOf(AuthenticationResult.Failure.class);
            var failure = (AuthenticationResult.Failure) result;
            assertThat(failure.reason()).isEqualTo(FailureReason.ACCOUNT_DISABLED);
        }
    }
}

