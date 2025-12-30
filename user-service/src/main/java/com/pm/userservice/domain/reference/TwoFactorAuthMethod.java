package com.pm.userservice.domain.reference;

/**
 * TwoFactorAuthMethod enum for normalized 2FA method options.
 * Maps to the 'two_factor_auth_methods' lookup table.
 */
public enum TwoFactorAuthMethod {
    SMS("SMS", "Verification code via text message"),
    EMAIL("Email", "Verification code via email"),
    AUTHENTICATOR_APP("Authenticator App", "TOTP via authenticator app like Google Authenticator"),
    PASSKEY("Passkey", "Hardware security key or biometric");

    private final String displayName;
    private final String description;

    TwoFactorAuthMethod(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return this.name();
    }
}

