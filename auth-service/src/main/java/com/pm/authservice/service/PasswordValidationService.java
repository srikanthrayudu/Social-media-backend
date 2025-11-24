package com.pm.authservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Industry-standard password validation service
 */
@Service
public class PasswordValidationService {

    @Value("${auth.password.min-length:8}")
    private int minLength;

    @Value("${auth.password.max-length:128}")
    private int maxLength;

    @Value("${auth.password.require-uppercase:true}")
    private boolean requireUppercase;

    @Value("${auth.password.require-lowercase:true}")
    private boolean requireLowercase;

    @Value("${auth.password.require-digit:true}")
    private boolean requireDigit;

    @Value("${auth.password.require-special:true}")
    private boolean requireSpecial;

    @Value("${auth.password.special-chars:!@#$%^&*()_+-=[]{}|;:,.<>?}")
    private String specialChars;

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
        if (password.length() < minLength) {
            errors.add("Password must be at least " + minLength + " characters long");
        }
        if (password.length() > maxLength) {
            errors.add("Password must not exceed " + maxLength + " characters");
        }

        // Character requirements
        if (requireUppercase && !Pattern.compile("[A-Z]").matcher(password).find()) {
            errors.add("Password must contain at least one uppercase letter");
        }
        if (requireLowercase && !Pattern.compile("[a-z]").matcher(password).find()) {
            errors.add("Password must contain at least one lowercase letter");
        }
        if (requireDigit && !Pattern.compile("\\d").matcher(password).find()) {
            errors.add("Password must contain at least one digit");
        }
        if (requireSpecial && !containsSpecialChar(password)) {
            errors.add("Password must contain at least one special character (" + specialChars + ")");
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
    public static class PasswordValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public PasswordValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() { return valid; }
        public List<String> getErrors() { return errors; }
        public String getErrorMessage() { return String.join("; ", errors); }
    }
}

