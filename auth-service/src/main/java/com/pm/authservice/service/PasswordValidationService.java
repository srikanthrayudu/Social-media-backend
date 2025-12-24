package com.pm.authservice.service;

import org.springframework.stereotype.Service;
import com.pm.authservice.config.AuthProperties;
import io.micrometer.observation.annotation.Observed;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Industry-standard password validation service
 */
@Service
@Observed(name = "password.validation.service")
public class PasswordValidationService {

    private final AuthProperties authProperties;

    public PasswordValidationService(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    // Common passwords to reject (should be expanded or use a library)
    private static final String[] COMMON_PASSWORDS = {
            "password", "123456", "12345678", "qwerty", "abc123", "monkey", "1234567",
            "letmein", "trustno1", "dragon", "baseball", "111111", "iloveyou", "master",
            "sunshine", "ashley", "bailey", "passw0rd", "shadow", "123123", "654321",
            "superman", "qazwsx", "michael", "football", "password1", "admin", "welcome"
    };

    /**
     * Validates password against all security policies
     */
    public PasswordValidationResult validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            errors.add("Password cannot be empty");
            return new PasswordValidationResult(false, errors);
        }

        // Length validation
        if (password.length() < authProperties.password().minLength()) {
            errors.add("Password must be at least " + authProperties.password().minLength() + " characters long");
        }
        if (password.length() > authProperties.password().maxLength()) {
            errors.add("Password must not exceed " + authProperties.password().maxLength() + " characters");
        }

        // Character requirements
        if (authProperties.password().requireUppercase() && !Pattern.compile("[A-Z]").matcher(password).find()) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (authProperties.password().requireLowercase() && !Pattern.compile("[a-z]").matcher(password).find()) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (authProperties.password().requireDigit() && !Pattern.compile("\\d").matcher(password).find()) {
            errors.add("Password must contain at least one digit");
        }
        if (authProperties.password().requireSpecial() && !containsSpecialChar(password)) {
            errors.add("Password must contain at least one special character ("
                    + authProperties.password().specialChars() + ")");
        }

        // Common password check
        String lowerPassword = password.toLowerCase();
        for (String common : COMMON_PASSWORDS) {
            if (lowerPassword.equals(common) || lowerPassword.contains(common)) {
                errors.add("Password is too common or easily guessable");
                break;
            }
        }

        // Sequential characters check
        if (hasSequentialCharacters(password)) {
            errors.add("Password should not contain sequential characters (e.g., 123, abc)");
        }

        // Repeated characters check
        if (hasRepeatedCharacters(password, 3)) {
            errors.add("Password should not contain more than 2 repeated characters in a row");
        }

        return new PasswordValidationResult(errors.isEmpty(), errors);
    }

    private boolean containsSpecialChar(String password) {
        String specialChars = authProperties.password().specialChars();
        for (char c : password.toCharArray()) {
            if (specialChars.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSequentialCharacters(String password) {
        String lower = password.toLowerCase();
        for (int i = 0; i < lower.length() - 2; i++) {
            char c1 = lower.charAt(i);
            char c2 = lower.charAt(i + 1);
            char c3 = lower.charAt(i + 2);

            // Check for sequential numbers (123, 234, etc.)
            if (Character.isDigit(c1) && c2 == c1 + 1 && c3 == c2 + 1) {
                return true;
            }
            // Check for sequential letters (abc, bcd, etc.)
            if (Character.isLetter(c1) && c2 == c1 + 1 && c3 == c2 + 1) {
                return true;
            }
        }
        return false;
    }

    private boolean hasRepeatedCharacters(String password, int maxRepeats) {
        int count = 1;
        for (int i = 1; i < password.length(); i++) {
            if (password.charAt(i) == password.charAt(i - 1)) {
                count++;
                if (count >= maxRepeats) {
                    return true;
                }
            } else {
                count = 1;
            }
        }
        return false;
    }

    /**
     * Result of password validation
     */
    public record PasswordValidationResult(boolean isValid, List<String> errors) {
        public String getErrorMessage() {
            return String.join("; ", errors);
        }
    }
}
