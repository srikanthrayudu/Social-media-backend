package com.pm.authservice.service;

import com.pm.authservice.config.AuthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

/**
 * Unit tests for PasswordValidationService.
 *
 * Uses Mockito to mock AuthProperties configuration.
 */
@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordValidationService Unit Tests")
class PasswordValidationServiceUnitTest {

    @Mock
    private AuthProperties authProperties;

    @Mock
    private AuthProperties.PasswordConfig passwordConfig;

    private PasswordValidationService validationService;

    @BeforeEach
    void setUp() {
        // Set up default password configuration
        given(authProperties.password()).willReturn(passwordConfig);
        given(passwordConfig.minLength()).willReturn(8);
        given(passwordConfig.maxLength()).willReturn(128);
        given(passwordConfig.requireUppercase()).willReturn(true);
        given(passwordConfig.requireLowercase()).willReturn(true);
        given(passwordConfig.requireDigit()).willReturn(true);
        given(passwordConfig.requireSpecial()).willReturn(true);
        given(passwordConfig.specialChars()).willReturn("!@#$%^&*");

        validationService = new PasswordValidationService(authProperties);
    }

    @Nested
    @DisplayName("Password Strength Validation")
    class PasswordStrength {

        @Test
        @DisplayName("Should accept strong password")
        void shouldAcceptStrongPassword() {
            // Given
            String strongPassword = "MyStr0ng@Password123";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(strongPassword);

            // Then
            assertThat(result.isValid()).isTrue();
        }

        @Test
        @DisplayName("Should reject password too short")
        void shouldRejectShortPassword() {
            // Given
            String shortPassword = "Ab1@";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(shortPassword);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject password without uppercase")
        void shouldRejectPasswordWithoutUppercase() {
            // Given
            String noUppercase = "password123@abc";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(noUppercase);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject password without lowercase")
        void shouldRejectPasswordWithoutLowercase() {
            // Given
            String noLowercase = "PASSWORD123@ABC";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(noLowercase);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject password without digit")
        void shouldRejectPasswordWithoutDigit() {
            // Given
            String noDigit = "Password@Strong";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(noDigit);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject password without special character")
        void shouldRejectPasswordWithoutSpecialChar() {
            // Given
            String noSpecial = "Password123abc";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(noSpecial);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject null password")
        void shouldRejectNullPassword() {
            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(null);

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject empty password")
        void shouldRejectEmptyPassword() {
            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate("");

            // Then
            assertThat(result.isValid()).isFalse();
        }

        @Test
        @DisplayName("Should reject common password")
        void shouldRejectCommonPassword() {
            // Given - "password" is in the common passwords list
            String commonPassword = "Password123@";

            // When
            PasswordValidationService.PasswordValidationResult result =
                validationService.validate(commonPassword);

            // Then - should be rejected as it contains "password"
            assertThat(result.isValid()).isFalse();
        }
    }
}

